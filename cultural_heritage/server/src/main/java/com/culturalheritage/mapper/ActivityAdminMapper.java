package com.culturalheritage.mapper;

import com.culturalheritage.entity.Activity;
import com.culturalheritage.entity.ActivityRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/** 管理端活动和报名审核的持久化访问。 */
@Mapper
public interface ActivityAdminMapper {
    List<Activity> findActivities(@Param("keyword") String keyword, @Param("activityType") Integer activityType,
                                  @Param("status") Integer status, @Param("offset") int offset,
                                  @Param("pageSize") int pageSize);

    long countActivities(@Param("keyword") String keyword, @Param("activityType") Integer activityType,
                         @Param("status") Integer status);

    Activity findActivityById(@Param("id") long id);

    int insertActivity(Activity activity);

    int updateActivity(Activity activity);

    int updateActivityStatus(@Param("id") long id, @Param("oldStatus") int oldStatus, @Param("status") int status);

    int softDeleteActivity(@Param("id") long id);

    List<ActivityRegistration> findRegistrations(@Param("activityId") long activityId,
                                                 @Param("reviewStatus") Integer reviewStatus,
                                                 @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countRegistrations(@Param("activityId") long activityId, @Param("reviewStatus") Integer reviewStatus);

    ActivityRegistration findRegistrationById(@Param("id") long id);

    ActivityRegistration lockRegistrationById(@Param("id") long id);

    int reviewRegistration(@Param("id") long id, @Param("reviewStatus") int reviewStatus);

    int checkInRegistration(@Param("id") long id, @Param("checkedInAt") LocalDateTime checkedInAt);
}
