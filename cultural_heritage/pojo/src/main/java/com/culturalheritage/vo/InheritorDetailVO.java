package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 传承人及关联作品。
 */
@Getter
@Setter
public class InheritorDetailVO extends InheritorVO {

    /** 非遗作品列表。 */
    private List<HeritageWorkVO> works;
}
