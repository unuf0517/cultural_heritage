package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.AdminWorkPageQueryDTO;
import com.culturalheritage.dto.HeritageMediaSaveDTO;
import com.culturalheritage.dto.HeritageWorkSaveDTO;
import com.culturalheritage.dto.WorkStatusDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminHeritageService;
import com.culturalheritage.vo.HeritageMediaVO;
import com.culturalheritage.vo.HeritageWorkDetailVO;
import com.culturalheritage.vo.HeritageWorkVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端非遗作品及作品媒体接口。
 */
@RestController
public class AdminHeritageController {
    private final AdminHeritageService service;

    public AdminHeritageController(AdminHeritageService service) {
        this.service = service;
    }

    /**
     * 组合筛选并分页查询后台作品。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 作品筛选、排序和分页条件
     * @return 作品分页
     */
    @GetMapping("/admin/works")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   AdminWorkPageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 新增草稿作品。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 作品内容
     * @return 新作品
     */
    @PostMapping("/admin/works")
    public Result<HeritageWorkVO> create(@RequestHeader(name = "Authorization", required = false) String token,
                                         @RequestBody HeritageWorkSaveDTO request) {
        return Result.success(service.create(token, request));
    }

    /**
     * 查看后台作品详情。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @return 作品详情
     */
    @GetMapping("/admin/works/{workId}")
    public Result<HeritageWorkDetailVO> detail(@RequestHeader(name = "Authorization", required = false) String token,
                                               @PathVariable long workId) {
        return Result.success(service.detail(token, workId));
    }

    /**
     * 修改作品基础信息。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param request 作品内容
     * @return 更新后的作品
     */
    @PutMapping("/admin/works/{workId}")
    public Result<HeritageWorkVO> update(@RequestHeader(name = "Authorization", required = false) String token,
                                         @PathVariable long workId,
                                         @RequestBody HeritageWorkSaveDTO request) {
        return Result.success(service.update(token, workId, request));
    }

    /**
     * 软删除草稿或已下架作品。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/works/{workId}")
    public Result<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long workId) {
        service.delete(token, workId);
        return Result.success();
    }

    /**
     * 推进作品状态。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param request 目标状态
     * @return 更新后的作品
     */
    @PutMapping("/admin/works/{workId}/status")
    public Result<HeritageWorkVO> status(@RequestHeader(name = "Authorization", required = false) String token,
                                         @PathVariable long workId, @RequestBody WorkStatusDTO request) {
        return Result.success(service.status(token, workId, request));
    }

    /**
     * 为作品添加媒体。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param request 媒体信息
     * @return 新媒体
     */
    @PostMapping("/admin/works/{workId}/media")
    public Result<HeritageMediaVO> addMedia(@RequestHeader(name = "Authorization", required = false) String token,
                                            @PathVariable long workId,
                                            @RequestBody HeritageMediaSaveDTO request) {
        return Result.success(service.addMedia(token, workId, request));
    }

    /**
     * 修改指定作品下的媒体。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param mediaId 媒体 ID
     * @param request 新媒体信息
     * @return 更新后的媒体
     */
    @PutMapping("/admin/works/{workId}/media/{mediaId}")
    public Result<HeritageMediaVO> updateMedia(@RequestHeader(name = "Authorization", required = false) String token,
                                               @PathVariable long workId, @PathVariable long mediaId,
                                               @RequestBody HeritageMediaSaveDTO request) {
        return Result.success(service.updateMedia(token, workId, mediaId, request));
    }

    /**
     * 移除指定作品下的媒体。
     *
     * @param token 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param mediaId 媒体 ID
     * @return 移除结果
     */
    @DeleteMapping("/admin/works/{workId}/media/{mediaId}")
    public Result<Void> deleteMedia(@RequestHeader(name = "Authorization", required = false) String token,
                                    @PathVariable long workId, @PathVariable long mediaId) {
        service.deleteMedia(token, workId, mediaId);
        return Result.success();
    }
}
