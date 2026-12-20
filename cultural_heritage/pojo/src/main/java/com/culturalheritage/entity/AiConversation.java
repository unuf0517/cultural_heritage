package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * AI 会话（{@code ai_conversation}）。
 */
@Getter
@Setter
public class AiConversation {

    /** 会话 ID。 */
    private Long id;

    /** 会话所属用户 ID。 */
    private Long userId;

    /** 会话标题。 */
    private String title;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 最近会话更新时间。 */
    private LocalDateTime updatedAt;
}
