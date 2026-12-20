package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * AI 对话消息（{@code ai_message}）。
 */
@Getter
@Setter
public class AiMessage {

    /** 消息 ID。 */
    private Long id;

    /** 会话 ID。 */
    private Long conversationId;

    /** 消息来源，user 表示用户，assistant 表示智能助手。 */
    private String role;

    /** 对话消息正文。 */
    private String content;

    /** 发送时间。 */
    private LocalDateTime createdAt;
}
