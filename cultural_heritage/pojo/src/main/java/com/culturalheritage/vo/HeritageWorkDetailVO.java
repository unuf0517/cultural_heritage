package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 非遗作品详情。
 */
@Getter
@Setter
public class HeritageWorkDetailVO extends HeritageWorkVO {

    /** 按展示顺序排列的作品媒体。 */
    private List<HeritageMediaVO> media;

    /** 创作者公开资料。 */
    private WorkCreatorVO creator;

    /** 传承人列表。 */
    private List<InheritorVO> inheritors;

    /** 同类作品推荐。 */
    private List<HeritageWorkVO> relatedWorks;
}
