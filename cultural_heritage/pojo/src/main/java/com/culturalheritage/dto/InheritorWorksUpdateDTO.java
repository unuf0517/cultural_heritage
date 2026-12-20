package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 设置关联作品。
 */
@Getter
@Setter
public class InheritorWorksUpdateDTO {

    /** 完整关联作品 ID 集合，传空数组解除全部关联，最多 100 项。必填。 */
    private List<String> workIds;
}
