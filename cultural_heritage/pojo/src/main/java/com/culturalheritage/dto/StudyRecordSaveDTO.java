package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 保存课程学习进度。
 */
@Getter
@Setter
public class StudyRecordSaveDTO {

    /** 最后学习的章节 ID。必填。 */
    private String lastChapterId;

    /** 视频续播位置，单位为秒，≥ 0。必填。 */
    private Integer positionSeconds;

    /** 学习进度百分比，0 至 100。必填。 */
    private Integer progress;
}
