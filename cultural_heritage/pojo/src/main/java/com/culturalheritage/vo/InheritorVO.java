package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 传承人资料。
 */
@Getter
@Setter
public class InheritorVO {

    /** 传承人 ID。 */
    private String id;

    /** 传承人姓名，最多 50 个字符。 */
    private String name;

    /** 传承人称号，最多 100 个字符。可为空。 */
    private String title;

    /** 所属地区，最多 100 个字符。可为空。 */
    private String region;

    /** 头像地址，最多 512 个字符。可为空。 */
    private String avatarUrl;

    /** 简介。可为空。 */
    private String introduction;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
