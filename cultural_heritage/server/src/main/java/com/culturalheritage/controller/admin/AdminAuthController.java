package com.culturalheritage.controller.admin;

import com.culturalheritage.auth.SessionArea;
import com.culturalheritage.dto.AdminLoginDTO;
import com.culturalheritage.dto.AvatarUpdateDTO;
import com.culturalheritage.dto.PasswordChangeDTO;
import com.culturalheritage.dto.ProfileUpdateDTO;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminProfileService;
import com.culturalheritage.service.LoginService;
import com.culturalheritage.vo.CaptchaVO;
import com.culturalheritage.vo.LoginVO;
import com.culturalheritage.vo.MenuVO;
import com.culturalheritage.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AdminAuthController {
    private final LoginService service;
    private final AdminProfileService profiles;

    public AdminAuthController(LoginService service, AdminProfileService profiles) {
        this.service = service;
        this.profiles = profiles;
    }

    /**
     * 获取管理员登录的图形验证码。
     *
     * @param servlet 当前 HTTP 请求
     * @return 验证码标识及图片
     */
    @GetMapping("/auth/captcha")
    public Result<CaptchaVO> captcha(HttpServletRequest servlet) {
        return Result.success(service.captcha(servlet.getRemoteAddr()));
    }

    /**
     * 使用账号密码及图形验证码登录管理端。
     *
     * @param request 管理员登录凭证
     * @param servlet 当前 HTTP 请求
     * @return 管理端 JWT 与管理员资料
     */
    @PostMapping("/admin/auth/login")
    public Result<LoginVO> login(@RequestBody AdminLoginDTO request, HttpServletRequest servlet) {
        return Result.success(service.adminLogin(request, servlet.getRemoteAddr()));
    }

    /**
     * 读取当前管理员资料。
     *
     * @param token Bearer 请求头
     * @return 当前管理员资料
     */
    @GetMapping("/admin/profile")
    public Result<UserVO> profile(@RequestHeader(name = "Authorization", required = false) String token) {
        return Result.success(service.profile(token, SessionArea.ADMIN));
    }

    /**
     * 修改当前管理员本人的资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 待更新的资料
     * @return 更新后的管理员资料
     */
    @PutMapping("/admin/profile")
    public Result<UserVO> updateProfile(@RequestHeader(name = "Authorization", required = false) String token,
                                        @RequestBody ProfileUpdateDTO request) {
        return Result.success(profiles.updateProfile(token, request));
    }

    /**
     * 替换当前管理员头像。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 新头像地址
     * @return 更新后的管理员资料
     */
    @PutMapping("/admin/profile/avatar")
    public Result<UserVO> updateAvatar(@RequestHeader(name = "Authorization", required = false) String token,
                                       @RequestBody AvatarUpdateDTO request) {
        return Result.success(profiles.updateAvatar(token, request));
    }

    /**
     * 修改当前管理员密码并注销旧会话。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 原密码和两次新密码
     * @return 修改结果
     */
    @PutMapping("/admin/profile/password")
    public Result<Void> changePassword(@RequestHeader(name = "Authorization", required = false) String token,
                                       @RequestBody PasswordChangeDTO request) {
        profiles.changePassword(token, request);
        return Result.success();
    }

    /**
     * 获取当前管理员获授权的菜单。
     *
     * @param token Bearer 请求头
     * @return 管理菜单树
     */
    @GetMapping("/admin/menus/me")
    public Result<List<MenuVO>> menus(@RequestHeader(name = "Authorization", required = false) String token) {
        return Result.success(service.menus(token, SessionArea.ADMIN));
    }
}
