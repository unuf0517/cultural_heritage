package com.culturalheritage.mapper;

import com.culturalheritage.mapper.projection.ReviewRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 管理端商品评价查询与软删除的持久化访问。 */
@Mapper
public interface ReviewAdminMapper {
    List<ReviewRecord> findReviews(@Param("orderNo") String orderNo, @Param("rating") Integer rating,
                                   @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countReviews(@Param("orderNo") String orderNo, @Param("rating") Integer rating);

    ReviewRecord findReviewById(@Param("id") long id);

    int softDeleteReview(@Param("id") long id);
}
