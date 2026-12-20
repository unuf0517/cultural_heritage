package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新建会话。
 */
@Getter
@Setter
public class ConversationCreateDTO {

    /** 会话标题，默认“新对话”，最多 100 个字符。可选。 */
    private String title;
}
