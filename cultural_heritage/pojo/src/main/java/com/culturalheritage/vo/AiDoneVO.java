package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 回答保存完成事件。
 */
@Getter
@Setter
public class AiDoneVO {

    /** 已保存的助手消息 ID。 */
    private String messageId;
}
