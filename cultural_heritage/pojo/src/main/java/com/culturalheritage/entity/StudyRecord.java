package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 每个用户每门课程一条续学记录（{@code study_record}）。
 */
@Getter
@Setter
public class StudyRecord {

    /** 学习记录 ID。 */
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 课程 ID。 */
    private Long courseId;

    /** 最后学习的章节 ID。 */
    private Long lastChapterId;

    /** 视频续播位置，单位秒。 */
    private Integer positionSeconds;

    /** 课程学习进度，取值 0 至 100。 */
    private Integer progress;

    /** 最后学习时间。 */
    private LocalDateTime updatedAt;
}
