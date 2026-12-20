package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.auth.JwtSessions;
import com.culturalheritage.auth.SessionArea;
import com.culturalheritage.dto.AvatarUpdateDTO;
import com.culturalheritage.dto.PasswordChangeDTO;
import com.culturalheritage.dto.ProfileUpdateDTO;
import com.culturalheritage.entity.SysUser;
import com.culturalheritage.exception.AuthException;
import com.culturalheritage.mapper.AccountMapper;
import com.culturalheritage.mapper.AdminAccessMapper;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.UserVO;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员本人资料、头像和密码维护。
 */
@Service
public class AdminProfileService {
    private final LoginService login;
    private final AccountMapper accounts;
    private final AdminAccessMapper access;
    private final JwtSessions sessions;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public AdminProfileService(LoginService login, AccountMapper accounts, AdminAccessMapper access,
                               JwtSessions sessions) {
        this.login = login;
        this.accounts = accounts;
        this.access = access;
        this.sessions = sessions;
    }

    /**
     * 更新管理员本人提交的资料字段；修改邮箱或手机号前消费绑定当前邮箱的验证码。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 待更新资料
     * @return 更新后的管理员资料
     */
    @Transactional
    public UserVO updateProfile(String header, ProfileUpdateDTO request) {
        AccountIdentity admin = login.requireAccount(header, SessionArea.ADMIN);
        if (request == null || (request.getNickname() == null && request.getRealName() == null
                && request.getAvatarUrl() == null && request.getEmail() == null
                && request.getPhone() == null && request.getGender() == null)) {
            throw AdminValues.bad("请至少提交一项资料变更");
        }
        SysUser patch = new SysUser();
        patch.setId(admin.getId());
        if (request.getNickname() != null) {
            patch.setNickname(profileText(request.getNickname(), 50, "昵称"));
        }
        if (request.getRealName() != null) {
            patch.setRealName(profileText(request.getRealName(), 50, "真实姓名"));
        }
        if (request.getAvatarUrl() != null) {
            patch.setAvatarUrl(AdminValues.required(request.getAvatarUrl(), 512));
        }
        if (request.getGender() != null) {
            patch.setGender(AdminValues.requiredEnum(request.getGender(), 0, 1, 2));
        }
        boolean contactChanged = false;
        if (request.getEmail() != null) {
            String email = AdminValues.email(request.getEmail());
            if (email == null) {
                throw AdminValues.bad("邮箱格式不正确");
            }
            patch.setEmail(email);
            contactChanged |= !email.equals(admin.getEmail());
        }
        if (request.getPhone() != null) {
            String phone = AdminValues.phone(request.getPhone());
            if (phone == null) {
                throw AdminValues.bad("手机号格式不正确");
            }
            patch.setPhone(phone);
            contactChanged |= !phone.equals(admin.getPhone());
        }
        if (contactChanged) {
            if (admin.getEmail() == null) {
                throw AdminValues.conflict("当前账号未绑定邮箱，无法核验身份");
            }
            String code = AdminValues.required(request.getVerificationCode(), 10);
            if (patch.getEmail() != null && access.countByEmail(patch.getEmail(), admin.getId()) > 0) {
                throw AdminValues.conflict("邮箱已被使用");
            }
            if (patch.getPhone() != null && access.countByPhone(patch.getPhone(), admin.getId()) > 0) {
                throw AdminValues.conflict("手机号已被使用");
            }
            if (!login.consumeEmailCode(admin.getEmail(), code)) {
                throw AdminValues.bad("验证码错误或已失效");
            }
        } else {
            if (patch.getEmail() != null && access.countByEmail(patch.getEmail(), admin.getId()) > 0) {
                throw AdminValues.conflict("邮箱已被使用");
            }
            if (patch.getPhone() != null && access.countByPhone(patch.getPhone(), admin.getId()) > 0) {
                throw AdminValues.conflict("手机号已被使用");
            }
        }
        access.updateUserProfile(patch);
        return ViewMapper.user(accounts.findById(admin.getId()));
    }

    /**
     * 替换当前管理员头像地址。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 头像地址
     * @return 更新后的管理员资料
     */
    @Transactional
    public UserVO updateAvatar(String header, AvatarUpdateDTO request) {
        AccountIdentity admin = login.requireAccount(header, SessionArea.ADMIN);
        String avatar = AdminValues.required(request == null ? null : request.getAvatarUrl(), 512);
        SysUser patch = new SysUser();
        patch.setId(admin.getId());
        patch.setAvatarUrl(avatar);
        access.updateUserProfile(patch);
        return ViewMapper.user(accounts.findById(admin.getId()));
    }

    /**
     * 核验原密码并更换密码，成功后注销该账号全部有效会话。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 原密码和两次新密码
     */
    @Transactional
    public void changePassword(String header, PasswordChangeDTO request) {
        AccountIdentity admin = login.requireAccount(header, SessionArea.ADMIN);
        if (request == null) {
            throw AdminValues.bad("请填写密码信息");
        }
        String oldPassword = AdminValues.password(request.getOldPassword());
        String newPassword = AdminValues.password(request.getNewPassword());
        String confirmPassword = AdminValues.password(request.getConfirmPassword());
        if (!newPassword.equals(confirmPassword)) {
            throw AdminValues.bad("两次输入的新密码不一致");
        }
        if (!passwords.matches(oldPassword, admin.getPasswordHash())) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "原密码错误");
        }
        access.updateUserPassword(admin.getId(), passwords.encode(newPassword));
        sessions.revokeUser(admin.getId());
    }

    private static String profileText(String value, int max, String label) {
        String result = value.strip();
        if (result.length() > max) {
            throw AdminValues.bad(label + "过长");
        }
        return result;
    }
}
