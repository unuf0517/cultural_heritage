package com.culturalheritage.controller.app;

import com.culturalheritage.auth.SessionArea;
import com.culturalheritage.dto.EmailCodeDTO;
import com.culturalheritage.dto.UserLoginDTO;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.LoginService;
import com.culturalheritage.vo.LoginVO;
import com.culturalheritage.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserAuthController {
    private final LoginService service;

    public UserAuthController(LoginService service) {
        this.service = service;
    }

    /**
     * 向普通用户或商家的邮箱发送登录验证码。
     *
     * @param request 邮箱及用途
     * @param servlet 当前 HTTP 请求
     * @return 通用发送结果
     */
    @PostMapping("/auth/codes")
    public Result<Void> sendCode(@RequestBody EmailCodeDTO request, HttpServletRequest servlet) {
        service.sendCode(request, servlet.getRemoteAddr());
        return Result.success();
    }

    /**
     * 通过邮箱验证码登录用户端。
     *
     * @param request 邮箱、验证码和登录期限偏好
     * @param servlet 当前 HTTP 请求
     * @return 用户端 JWT 与账号资料
     */
    @PostMapping("/auth/login")
    public Result<LoginVO> login(@RequestBody UserLoginDTO request, HttpServletRequest servlet) {
        return Result.success(service.userLogin(request, servlet.getRemoteAddr()));
    }

    /**
     * 查询用户端当前账号及最新角色。
     *
     * @param token Bearer 请求头
     * @return 当前账号资料
     */
    @GetMapping("/app/profile")
    public Result<UserVO> profile(@RequestHeader(name = "Authorization", required = false) String token) {
        return Result.success(service.profile(token, SessionArea.USER));
    }

    /**
     * 注销当前用户端或管理端会话。
     *
     * @param token Bearer 请求头
     * @return 注销结果
     */
    @PostMapping("/auth/logout")
    public Result<Void> logout(@RequestHeader(name = "Authorization", required = false) String token) {
        service.logout(token);
        return Result.success();
    }
}
