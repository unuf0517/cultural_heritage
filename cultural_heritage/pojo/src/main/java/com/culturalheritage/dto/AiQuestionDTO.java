package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 发送消息并接收流式回答。
 */
@Getter
@Setter
public class AiQuestionDTO {

    /** 本次用户提问，最多 4000 个字符。必填。 */
    private String content;
}
