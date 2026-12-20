package com.culturalheritage.service;

import com.culturalheritage.dto.ActivityRegistrationDTO;
import com.culturalheritage.dto.ActivitySaveDTO;
import com.culturalheritage.dto.ActivityStatusDTO;
import com.culturalheritage.dto.AdminActivityPageQueryDTO;
import com.culturalheritage.dto.RegistrationPageQueryDTO;
import com.culturalheritage.dto.RegistrationReviewDTO;
import com.culturalheritage.entity.Activity;
import com.culturalheritage.entity.ActivityRegistration;
import com.culturalheritage.mapper.ActivityAdminMapper;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.ActivityRegistrationVO;
import com.culturalheritage.vo.ActivityVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理端活动、报名审核与签到。
 */
@Service
public class AdminActivityService {
    private final LoginService login;
    private final ActivityAdminMapper activities;

    public AdminActivityService(LoginService login, ActivityAdminMapper activities) {
        this.login = login;
        this.activities = activities;
    }

    /**
     * 按标题、类型和状态分页查询活动。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 查询条件
     * @return 活动分页
     */
    public PageResult list(String header, AdminActivityPageQueryDTO query) {
        login.requireAdmin(header, "activity:manage");
        AdminActivityPageQueryDTO request = query == null ? new AdminActivityPageQueryDTO() : query;
        String keyword = AdminValues.text(request.getKeyword(), 200);
        Integer type = AdminValues.optionalEnum(request.getActivityType(), 1, 2, 3, 4);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1, 2, 3);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<Activity> rows = activities.findActivities(keyword, type, status,
                AdminValues.offset(page, size), size);
        List<ActivityVO> records = new ArrayList<>();
        for (Activity row : rows) {
            records.add(ViewMapper.activity(row));
        }
        return ViewMapper.page(activities.countActivities(keyword, type, status), records);
    }

    /**
     * 查看管理端活动详情。
     *
     * @param header 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @return 活动详情
     */
    public ActivityVO detail(String header, long activityId) {
        login.requireAdmin(header, "activity:manage");
        return ViewMapper.activity(activity(activityId));
    }

    /**
     * 创建一份草稿活动。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 活动信息
     * @return 新活动
     */
    @Transactional
    public ActivityVO create(String header, ActivitySaveDTO request) {
        login.requireAdmin(header, "activity:manage");
        Activity activity = new Activity();
        fill(activity, request);
        activity.setStatus(0);
        activity.setIsDeleted(0);
        activities.insertActivity(activity);
        return ViewMapper.activity(activity(activity.getId()));
    }

    /**
     * 修改未删除活动的内容和时间。
     *
     * @param header 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @param request 活动信息
     * @return 更新后的活动
     */
    @Transactional
    public ActivityVO update(String header, long activityId, ActivitySaveDTO request) {
        login.requireAdmin(header, "activity:manage");
        activity(activityId);
        Activity activity = new Activity();
        activity.setId(activityId);
        fill(activity, request);
        activities.updateActivity(activity);
        return ViewMapper.activity(activity(activityId));
    }

    /**
     * 软删除活动并保留历史报名签到记录。
     *
     * @param header 管理端 Bearer 请求头
     * @param activityId 活动 ID
     */
    @Transactional
    public void delete(String header, long activityId) {
        login.requireAdmin(header, "activity:manage");
        activity(activityId);
        activities.softDeleteActivity(activityId);
    }

    /**
     * 按单向顺序推进活动状态，不允许跳级或回退。
     *
     * @param header 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @param request 目标状态
     * @return 更新后的活动
     */
    @Transactional
    public ActivityVO status(String header, long activityId, ActivityStatusDTO request) {
        login.requireAdmin(header, "activity:manage");
        if (request == null) {
            throw AdminValues.bad("请填写活动状态");
        }
        int target = AdminValues.requiredEnum(request.getStatus(), 0, 1, 2, 3);
        Activity activity = activity(activityId);
        if (target != activity.getStatus() + 1) {
            throw AdminValues.conflict("活动状态只能按顺序推进");
        }
        if (activities.updateActivityStatus(activityId, activity.getStatus(), target) != 1) {
            throw AdminValues.conflict("活动状态已变化");
        }
        return ViewMapper.activity(activity(activityId));
    }

    /**
     * 分页查询指定活动的报名，可按审核状态筛选。
     *
     * @param header 管理端 Bearer 请求头
     * @param activityId 活动 ID
     * @param query 审核状态及分页条件
     * @return 报名分页
     */
    public PageResult registrations(String header, long activityId, RegistrationPageQueryDTO query) {
        login.requireAdmin(header, "registration:manage");
        activity(activityId);
        RegistrationPageQueryDTO request = query == null ? new RegistrationPageQueryDTO() : query;
        Integer reviewStatus = AdminValues.optionalEnum(request.getReviewStatus(), 0, 1, 2);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<ActivityRegistration> rows = activities.findRegistrations(activityId, reviewStatus,
                AdminValues.offset(page, size), size);
        List<ActivityRegistrationVO> records = new ArrayList<>();
        for (ActivityRegistration row : rows) {
            records.add(ViewMapper.registration(row));
        }
        return ViewMapper.page(activities.countRegistrations(activityId, reviewStatus), records);
    }

    /**
     * 将待审报名改为通过或拒绝，不重复处理已审核报名。
     *
     * @param header 管理端 Bearer 请求头
     * @param registrationId 报名 ID
     * @param request 审核结果
     * @return 更新后的报名
     */
    @Transactional
    public ActivityRegistrationVO reviewRegistration(String header, long registrationId,
                                                     RegistrationReviewDTO request) {
        login.requireAdmin(header, "registration:manage");
        if (request == null) {
            throw AdminValues.bad("请填写审核结果");
        }
        int result = AdminValues.requiredEnum(request.getReviewStatus(), 1, 2);
        ActivityRegistration registration = activities.findRegistrationById(registrationId);
        if (registration == null) {
            throw AdminValues.notFound("活动报名");
        }
        if (activities.findActivityById(registration.getActivityId()) == null) {
            throw AdminValues.notFound("活动");
        }
        if (!Integer.valueOf(0).equals(registration.getReviewStatus())
                || activities.reviewRegistration(registrationId, result) != 1) {
            throw AdminValues.conflict("报名已审核");
        }
        return ViewMapper.registration(activities.findRegistrationById(registrationId));
    }

    /**
     * 为进行中活动的已通过报名签到；重复签到返回首次签到记录。
     *
     * @param header 管理端 Bearer 请求头
     * @param registrationId 报名 ID
     * @return 报名或签到结果
     */
    @Transactional
    public ActivityRegistrationVO checkIn(String header, long registrationId) {
        login.requireAdmin(header, "registration:manage");
        ActivityRegistration registration = activities.lockRegistrationById(registrationId);
        if (registration == null) {
            throw AdminValues.notFound("活动报名");
        }
        if (registration.getCheckedInAt() != null) {
            return ViewMapper.registration(registration);
        }
        if (!Integer.valueOf(1).equals(registration.getReviewStatus())) {
            throw AdminValues.conflict("报名尚未审核通过");
        }
        Activity activity = activities.findActivityById(registration.getActivityId());
        if (activity == null) {
            throw AdminValues.notFound("活动");
        }
        if (!Integer.valueOf(2).equals(activity.getStatus())) {
            throw AdminValues.conflict("活动不在进行中");
        }
        if (activities.checkInRegistration(registrationId, LocalDateTime.now(AdminValues.ZONE)) != 1) {
            throw AdminValues.conflict("签到状态已变化");
        }
        return ViewMapper.registration(activities.findRegistrationById(registrationId));
    }

    private Activity activity(long id) {
        Activity activity = activities.findActivityById(id);
        if (activity == null) {
            throw AdminValues.notFound("活动");
        }
        return activity;
    }

    private static void fill(Activity activity, ActivitySaveDTO request) {
        if (request == null) {
            throw AdminValues.bad("请填写活动信息");
        }
        activity.setTitle(AdminValues.required(request.getTitle(), 200));
        activity.setActivityType(AdminValues.requiredEnum(request.getActivityType(), 1, 2, 3, 4));
        LocalDateTime start = AdminValues.databaseTime(request.getStartAt());
        LocalDateTime end = AdminValues.databaseTime(request.getEndAt());
        if (start == null || end == null) {
            throw AdminValues.bad("请填写活动起止时间");
        }
        if (!end.isAfter(start)) {
            throw AdminValues.bad("活动结束时间必须晚于开始时间");
        }
        activity.setStartAt(start);
        activity.setEndAt(end);
        activity.setCoverUrl(AdminValues.text(request.getCoverUrl(), 512));
        activity.setLocation(AdminValues.text(request.getLocation(), 255));
        activity.setDescription(request.getDescription());
    }
}
