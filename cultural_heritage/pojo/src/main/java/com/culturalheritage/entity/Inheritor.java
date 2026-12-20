package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 传承人档案（{@code inheritor}）。
 */
@Getter
@Setter
public class Inheritor {

    /** 传承人 ID。 */
    private Long id;

    /** 姓名。 */
    private String name;

    /** 称号，可为空。 */
    private String title;

    /** 地区，可为空。 */
    private String region;

    /** 头像地址，可为空。 */
    private String avatarUrl;

    /** 个人经历、技艺特点和传承故事，可为空。 */
    private String introduction;

    /** 删除标记，0 正常，1 逻辑删除。 */
    private Integer isDeleted;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
