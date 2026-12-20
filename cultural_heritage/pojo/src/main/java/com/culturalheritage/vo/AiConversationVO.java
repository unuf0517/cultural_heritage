package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * AI 会话。
 */
@Getter
@Setter
public class AiConversationVO {

    /** 会话 ID。 */
    private String id;

    /** 会话标题，最多 100 个字符。 */
    private String title;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 最近更新时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
