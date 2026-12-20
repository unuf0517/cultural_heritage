package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 用户端首页。
 */
@Getter
@Setter
public class HomeVO {

    /** 非遗作品列表。 */
    private List<HeritageWorkVO> works;

    /** 近期活动。 */
    private List<ActivityVO> activities;

    /** 传承人列表。 */
    private List<InheritorVO> inheritors;

    /** 在线课程。 */
    private List<CourseVO> courses;
}
