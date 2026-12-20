package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * AI 消息。
 */
@Getter
@Setter
public class AiMessageVO {

    /** 消息 ID。 */
    private String id;

    /** 会话 ID。 */
    private String conversationId;

    /** 消息发送方，user 用户，assistant 智能助手。 */
    private String role;

    /** 消息正文。 */
    private String content;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;
}
