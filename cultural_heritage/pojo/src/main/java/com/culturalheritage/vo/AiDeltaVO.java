package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 增量回答事件。
 */
@Getter
@Setter
public class AiDeltaVO {

    /** 本次新增的回答文本。 */
    private String content;
}
