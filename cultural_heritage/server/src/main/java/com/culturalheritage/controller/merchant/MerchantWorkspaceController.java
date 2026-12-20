package com.culturalheritage.controller.merchant;

import com.culturalheritage.auth.SessionArea;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.LoginService;
import com.culturalheritage.vo.MenuVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MerchantWorkspaceController {
    private final LoginService service;

    public MerchantWorkspaceController(LoginService service) {
        this.service = service;
    }

    /**
     * 使用现有用户端会话进入商家工作台。
     *
     * @param token 用户端 Bearer 请求头
     * @return 当前商家获授权的菜单树
     */
    @GetMapping("/merchant/menus/me")
    public Result<List<MenuVO>> menus(@RequestHeader(name = "Authorization", required = false) String token) {
        return Result.success(service.menus(token, SessionArea.MERCHANT));
    }
}
