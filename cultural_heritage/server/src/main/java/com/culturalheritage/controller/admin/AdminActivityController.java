package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.ActivitySaveDTO;
import com.culturalheritage.dto.ActivityStatusDTO;
import com.culturalheritage.dto.AdminActivityPageQueryDTO;
import com.culturalheritage.dto.RegistrationPageQueryDTO;
import com.culturalheritage.dto.RegistrationReviewDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminActivityService;
import com.culturalheritage.vo.ActivityRegistrationVO;
import com.culturalheritage.vo.ActivityVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端活动、报名审核和签到接口。
 */
@RestController
public class AdminActivityController {
    private final AdminActivityService service;

    public AdminActivityController(AdminActivityService service) {
        this.service = service;
    }

    /**
     * 分页查询包含草稿的活动。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 活动筛选和分页条件
     * @return 活动分页
     */
    @GetMapping("/admin/activities")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   AdminActivityPageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 新增草稿活动。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 活动信息
     * @return 新活动
     */
    @PostMapping("/admin/activities")
    public Result<ActivityVO> create(@RequestHeader(name = "Authorization", required = false) String token,
                                     @RequestBody ActivitySaveDTO request) {
        return Result.success(service.create(token, request));
    }

    /**
     * 查看活动详情。
     *
     * @param token 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @return 活动详情
     */
    @GetMapping("/admin/activities/{activityId}")
    public Result<ActivityVO> detail(@RequestHeader(name = "Authorization", required = false) String token,
                                     @PathVariable long activityId) {
        return Result.success(service.detail(token, activityId));
    }

    /**
     * 修改活动内容及起止时间。
     *
     * @param token 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @param request 活动信息
     * @return 更新后的活动
     */
    @PutMapping("/admin/activities/{activityId}")
    public Result<ActivityVO> update(@RequestHeader(name = "Authorization", required = false) String token,
                                     @PathVariable long activityId, @RequestBody ActivitySaveDTO request) {
        return Result.success(service.update(token, activityId, request));
    }

    /**
     * 软删除活动并保留报名历史。
     *
     * @param token 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/activities/{activityId}")
    public Result<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long activityId) {
        service.delete(token, activityId);
        return Result.success();
    }

    /**
     * 推进活动状态。
     *
     * @param token 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @param request 目标状态
     * @return 更新后的活动
     */
    @PutMapping("/admin/activities/{activityId}/status")
    public Result<ActivityVO> status(@RequestHeader(name = "Authorization", required = false) String token,
                                     @PathVariable long activityId, @RequestBody ActivityStatusDTO request) {
        return Result.success(service.status(token, activityId, request));
    }

    /**
     * 分页查询指定活动的报名。
     *
     * @param token 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @param query 审核状态和分页条件
     * @return 报名分页
     */
    @GetMapping("/admin/activities/{activityId}/registrations")
    public Result<PageResult> registrations(@RequestHeader(name = "Authorization", required = false) String token,
                                            @PathVariable long activityId,
                                            RegistrationPageQueryDTO query) {
        return Result.success(service.registrations(token, activityId, query));
    }

    /**
     * 审核待审活动报名。
     *
     * @param token 管理端 Bearer 请求头
     * @param registrationId 报名 ID
     * @param request 审核结论
     * @return 更新后的报名
     */
    @PutMapping("/admin/registrations/{registrationId}/review")
    public Result<ActivityRegistrationVO> reviewRegistration(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long registrationId, @RequestBody RegistrationReviewDTO request) {
        return Result.success(service.reviewRegistration(token, registrationId, request));
    }

    /**
     * 为进行中活动的已通过报名签到。
     *
     * @param token 管理端 Bearer 请求头
     * @param registrationId 报名 ID
     * @return 报名或首次签到记录
     */
    @PostMapping("/admin/registrations/{registrationId}/check-in")
    public Result<ActivityRegistrationVO> checkIn(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long registrationId) {
        return Result.success(service.checkIn(token, registrationId));
    }
}
