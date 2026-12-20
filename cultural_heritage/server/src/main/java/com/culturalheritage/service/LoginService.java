package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.auth.JwtSessions;
import com.culturalheritage.auth.LoginChallenges;
import com.culturalheritage.auth.SessionArea;
import com.culturalheritage.dto.AdminLoginDTO;
import com.culturalheritage.dto.EmailCodeDTO;
import com.culturalheritage.dto.UserLoginDTO;
import com.culturalheritage.exception.AuthException;
import com.culturalheritage.mapper.AccountMapper;
import com.culturalheritage.vo.CaptchaVO;
import com.culturalheritage.vo.LoginVO;
import com.culturalheritage.vo.MenuVO;
import com.culturalheritage.vo.UserVO;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class LoginService {
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final ZoneId DATABASE_ZONE = ZoneId.of("Asia/Shanghai");
    private static final String CAPTCHA_ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private final SecureRandom random = new SecureRandom();
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final String absentPasswordHash = passwords.encode(UUID.randomUUID().toString());
    private final AccountMapper accounts;
    private final LoginChallenges challenges;
    private final JwtSessions sessions;
    private final LoginMailer mailer;

    public LoginService(AccountMapper accounts, LoginChallenges challenges, JwtSessions sessions, LoginMailer mailer) {
        this.accounts = accounts;
        this.challenges = challenges;
        this.sessions = sessions;
        this.mailer = mailer;
    }

    /**
     * 向可登录的用户端账号发送一次性验证码，统一回应以保护账号信息。
     *
     * @param request 邮箱与登录用途
     * @param source 请求来源地址
     */
    public void sendCode(EmailCodeDTO request, String source) {
        String email = email(request.getEmail());
        if (!"login".equals(request.getPurpose())) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "当前仅支持发送登录验证码");
        }
        mailer.requireConfigured();
        challenges.limit("email-source:" + source, 20, 60);
        challenges.limit("email-address:" + email, 1, 60);
        AccountIdentity account = accounts.findByEmail(email);
        if (account == null || !account.isEnabled()) {
            return;
        }
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        String key = "email:" + email;
        challenges.put(key, code, 300, 5);
        try {
            mailer.send(email, code);
        } catch (AuthException exception) {
            challenges.discard(key, code);
            throw exception;
        }
    }

    /**
     * 生成管理员登录所需的一次性图形验证码。
     *
     * @param source 请求来源地址
     * @return 验证码标识和 PNG 图片
     */
    public CaptchaVO captcha(String source) {
        challenges.limit("captcha-source:" + source, 30, 60);
        String id = UUID.randomUUID().toString();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            code.append(CAPTCHA_ALPHABET.charAt(random.nextInt(CAPTCHA_ALPHABET.length())));
        }
        CaptchaVO response = new CaptchaVO();
        response.setCaptchaId(id);
        response.setImage(captchaImage(code.toString()));
        challenges.put("captcha:" + id, code.toString(), 120, 1);
        return response;
    }

    /**
     * 核验邮件验证码并签发普通用户或商家的用户端令牌。
     *
     * @param request 邮箱、验证码及登录期限偏好
     * @param source 请求来源地址
     * @return 用户端令牌、有效期及账号资料
     */
    public LoginVO userLogin(UserLoginDTO request, String source) {
        String email = email(request.getEmail());
        String code = required(request.getCode(), 6);
        if (!code.matches("[0-9]{6}")) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "请输入六位数字验证码");
        }
        challenges.limit("user-login:" + source, 30, 60);
        if (!challenges.consume("email:" + email, code)) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "验证码错误或已失效");
        }
        return login(accounts.findByEmail(email), SessionArea.USER, request.getRememberMe());
    }

    /**
     * 核验图形验证码、用户名和 BCrypt 密码，仅为管理员签发管理端令牌。
     *
     * @param request 管理员登录凭证及登录期限偏好
     * @param source 请求来源地址
     * @return 管理端令牌、有效期及账号资料
     */
    public LoginVO adminLogin(AdminLoginDTO request, String source) {
        String username = required(request.getUsername(), 50);
        String password = request.getPassword();
        if (password == null || password.length() < 8 || password.length() > 64
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "请输入有效的管理员密码");
        }
        String id = required(request.getCaptchaId(), 64);
        String code = required(request.getCaptchaCode(), 10).toUpperCase(Locale.ROOT);
        challenges.limit("admin-login:" + source, 20, 60);
        if (!challenges.consume("captcha:" + id, code)) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "图形验证码错误或已失效");
        }
        challenges.limit("admin-account:" + username.toLowerCase(Locale.ROOT), 10, 300);
        AccountIdentity account = accounts.findByUsername(username);
        boolean eligible = allowed(account, SessionArea.ADMIN);
        if (!passwords.matches(password, eligible ? account.getPasswordHash() : absentPasswordHash) || !eligible) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return login(account, SessionArea.ADMIN, request.getRememberMe());
    }

    /**
     * 读取受保护入口对应的账号资料，以当前角色为准。
     *
     * @param header Bearer 请求头
     * @param area 入口要求的登录端和角色
     * @return 当前账号资料
     */
    public UserVO profile(String header, SessionArea area) {
        return toUser(requireAccount(header, area));
    }

    /**
     * 按当前角色读取启用且获授权的菜单树。
     *
     * @param header Bearer 请求头
     * @param area 要求的管理端或商家工作台权限
     * @return 本角色可用的菜单树
     */
    public List<MenuVO> menus(String header, SessionArea area) {
        AccountIdentity account = requireAccount(header, area);
        Map<String, List<MenuVO>> byParent = new HashMap<>();
        for (MenuVO menu : accounts.findEnabledMenus(account.getRoleId())) {
            byParent.computeIfAbsent(menu.getParentId(), ignored -> new ArrayList<>()).add(menu);
        }
        for (List<MenuVO> siblings : byParent.values()) {
            for (MenuVO sibling : siblings) {
                sibling.setChildren(byParent.getOrDefault(sibling.getId(), List.of()));
            }
        }
        return byParent.getOrDefault(null, List.of());
    }

    /**
     * 注销当前有效令牌，两端可用。
     *
     * @param header Bearer 请求头
     */
    public void logout(String header) {
        sessions.revoke(sessions.read(header));
    }

    /**
     * 消费一次已发送到指定邮箱的验证码，供管理员修改联系方式时核验本人身份。
     *
     * @param email 当前账号邮箱
     * @param code 邮件验证码
     * @return 验证码是否正确且未过期
     */
    public boolean consumeEmailCode(String email, String code) {
        if (email == null || code == null) {
            return false;
        }
        return challenges.consume("email:" + email, code);
    }

    private LoginVO login(AccountIdentity account, SessionArea area, Boolean remember) {
        if (!allowed(account, area)) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "账号无法登录");
        }
        JwtSessions.IssuedToken issued = sessions.issue(account.getId(), area, Boolean.TRUE.equals(remember));
        LoginVO result = new LoginVO();
        result.setToken(issued.token());
        result.setExpiresIn(issued.expiresIn());
        result.setUser(toUser(account));
        return result;
    }

    /**
     * 读取当前会话的账号，并按数据库中的最新角色校验所属端。
     *
     * @param header Bearer 请求头
     * @param area 入口要求的登录端和角色
     * @return 当前有效账号
     */
    public AccountIdentity requireAccount(String header, SessionArea area) {
        JwtSessions.Session session = sessions.read(header);
        AccountIdentity account = accounts.findById(session.userId());
        if (account == null || !account.isEnabled()) {
            sessions.revoke(session);
            throw new AuthException(HttpStatus.UNAUTHORIZED, "账号或角色已停用");
        }
        if (!session.audience().equals(area.audience()) || !area.allows(account.getAccountType())) {
            throw new AuthException(HttpStatus.FORBIDDEN, "当前账号无权访问此入口");
        }
        return account;
    }

    /**
     * 校验当前管理员具备指定操作权限。
     *
     * @param header Bearer 请求头
     * @param permission 权限码；为空时只要求有效管理员身份
     * @return 当前管理员账号
     */
    public AccountIdentity requireAdmin(String header, String permission) {
        AccountIdentity account = requireAccount(header, SessionArea.ADMIN);
        if (permission != null && !hasPermission(account, permission)) {
            throw new AuthException(HttpStatus.FORBIDDEN, "当前账号没有此操作权限");
        }
        return account;
    }

    /**
     * 判断指定账号的当前角色是否具有权限码。
     *
     * @param account 当前账号
     * @param permission 权限码
     * @return 是否具有权限
     */
    public boolean hasPermission(AccountIdentity account, String permission) {
        return permission == null || accounts.findPermissionCodes(account.getRoleId()).contains(permission);
    }

    private static boolean allowed(AccountIdentity account, SessionArea area) {
        return account != null && account.isEnabled() && area.allows(account.getAccountType());
    }

    /**
     * 将数据库账号转换为接口账号视图。
     *
     * @param account 数据库账号及当前角色信息
     * @return 账号视图
     */
    public static UserVO toUser(AccountIdentity account) {
        UserVO result = new UserVO();
        result.setId(account.getId().toString());
        result.setRoleId(account.getRoleId().toString());
        result.setAccountType(account.getAccountType());
        result.setUsername(account.getUsername());
        result.setStatus(account.getStatus());
        result.setNickname(account.getNickname());
        result.setRealName(account.getRealName());
        result.setAvatarUrl(account.getAvatarUrl());
        result.setEmail(account.getEmail());
        result.setPhone(account.getPhone());
        result.setGender(account.getGender());
        result.setCreatedAt(account.getCreatedAt().atZone(DATABASE_ZONE).toOffsetDateTime());
        result.setUpdatedAt(account.getUpdatedAt().atZone(DATABASE_ZONE).toOffsetDateTime());
        return result;
    }

    private static String email(String input) {
        String normalized = required(input, 128).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalized).matches()) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "请输入有效的邮箱地址");
        }
        return normalized;
    }

    private static String required(String input, int maximum) {
        if (input == null || input.isBlank() || input.strip().length() > maximum) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "请检查必填项和输入长度");
        }
        return input.strip();
    }

    private String captchaImage(String code) {
        BufferedImage image = new BufferedImage(158, 50, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        try {
            graphics.setColor(new Color(238, 243, 244));
            graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 29));
            for (int i = 0; i < 12; i++) {
                graphics.setColor(new Color(110 + random.nextInt(95), 139 + random.nextInt(90), 166 + random.nextInt(80)));
                graphics.drawLine(random.nextInt(158), random.nextInt(50), random.nextInt(158), random.nextInt(50));
            }
            for (int i = 0; i < code.length(); i++) {
                graphics.setColor(new Color(10 + random.nextInt(48), 23 + random.nextInt(48), 45 + random.nextInt(64)));
                graphics.drawString(code.substring(i, i + 1), 10 + i * 28, 35 + random.nextInt(9) - 4);
            }
        } finally {
            graphics.dispose();
        }
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException exception) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "图形验证码暂时不可用");
        }
    }
}
