package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.InheritorPageQueryDTO;
import com.culturalheritage.dto.InheritorSaveDTO;
import com.culturalheritage.dto.InheritorWorksUpdateDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminInheritorService;
import com.culturalheritage.vo.InheritorDetailVO;
import com.culturalheritage.vo.InheritorVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端传承人档案及作品关联接口。
 */
@RestController
public class AdminInheritorController {
    private final AdminInheritorService service;

    public AdminInheritorController(AdminInheritorService service) {
        this.service = service;
    }

    /**
     * 分页查询传承人。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 姓名、称号、地区和分页条件
     * @return 传承人分页
     */
    @GetMapping("/admin/inheritors")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   InheritorPageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 新增传承人。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 传承人资料
     * @return 新传承人
     */
    @PostMapping("/admin/inheritors")
    public Result<InheritorVO> create(@RequestHeader(name = "Authorization", required = false) String token,
                                      @RequestBody InheritorSaveDTO request) {
        return Result.success(service.create(token, request));
    }

    /**
     * 查看传承人详情和已关联作品。
     *
     * @param token 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @return 传承人详情
     */
    @GetMapping("/admin/inheritors/{inheritorId}")
    public Result<InheritorDetailVO> detail(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long inheritorId) {
        return Result.success(service.detail(token, inheritorId));
    }

    /**
     * 修改传承人基本资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @param request 传承人资料
     * @return 更新后的传承人
     */
    @PutMapping("/admin/inheritors/{inheritorId}")
    public Result<InheritorVO> update(@RequestHeader(name = "Authorization", required = false) String token,
                                      @PathVariable long inheritorId,
                                      @RequestBody InheritorSaveDTO request) {
        return Result.success(service.update(token, inheritorId, request));
    }

    /**
     * 软删除传承人。
     *
     * @param token 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/inheritors/{inheritorId}")
    public Result<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long inheritorId) {
        service.delete(token, inheritorId);
        return Result.success();
    }

    /**
     * 整体替换传承人的关联作品。
     *
     * @param token 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @param request 完整作品 ID 列表
     * @return 更新后的传承人详情
     */
    @PutMapping("/admin/inheritors/{inheritorId}/works")
    public Result<InheritorDetailVO> setWorks(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long inheritorId, @RequestBody InheritorWorksUpdateDTO request) {
        return Result.success(service.setWorks(token, inheritorId, request));
    }
}
