package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 课程续学记录。
 */
@Getter
@Setter
public class StudyRecordVO {

    /** 学习记录 ID。 */
    private String id;

    /** 课程 ID。 */
    private String courseId;

    /** 最后学习的章节 ID。 */
    private String lastChapterId;

    /** 视频续播位置，单位为秒，≥ 0。 */
    private Integer positionSeconds;

    /** 学习进度百分比，0 至 100。 */
    private Integer progress;

    /** 最后学习时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime updatedAt;
}
