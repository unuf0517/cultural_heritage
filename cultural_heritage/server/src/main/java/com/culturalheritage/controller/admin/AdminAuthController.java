package com.culturalheritage.controller.admin;

import com.culturalheritage.auth.SessionArea;
import com.culturalheritage.dto.AdminLoginDTO;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.LoginService;
import com.culturalheritage.vo.CaptchaVO;
import com.culturalheritage.vo.LoginVO;
import com.culturalheritage.vo.MenuVO;
import com.culturalheritage.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AdminAuthController {
    private final LoginService service;

    public AdminAuthController(LoginService service) {
        this.service = service;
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
