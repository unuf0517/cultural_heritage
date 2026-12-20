package com.culturalheritage.mapper;

import com.culturalheritage.entity.HeritageMedia;
import com.culturalheritage.entity.HeritageWork;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** 管理端非遗作品和作品媒体的持久化访问。 */
@Mapper
public interface HeritageAdminMapper {
    List<HeritageWork> findWorks(@Param("keyword") String keyword, @Param("category") String category,
                                @Param("region") String region, @Param("status") Integer status,
                                @Param("createdFrom") LocalDateTime createdFrom,
                                @Param("createdTo") LocalDateTime createdTo, @Param("sort") String sort,
                                @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countWorks(@Param("keyword") String keyword, @Param("category") String category,
                    @Param("region") String region, @Param("status") Integer status,
                    @Param("createdFrom") LocalDateTime createdFrom,
                    @Param("createdTo") LocalDateTime createdTo);

    HeritageWork findWorkById(@Param("id") long id);

    List<HeritageWork> findWorksByIds(@Param("ids") Collection<Long> ids);

    List<HeritageWork> findRelatedWorks(@Param("category") String category, @Param("excludeId") long excludeId);

    int insertWork(HeritageWork work);

    int updateWork(HeritageWork work);

    int updateWorkStatus(@Param("id") long id, @Param("status") int status,
                         @Param("publishedAt") LocalDateTime publishedAt);

    int softDeleteWork(@Param("id") long id);

    List<HeritageMedia> findMediaByWorkIds(@Param("workIds") Collection<Long> workIds);

    List<HeritageMedia> findMediaByIds(@Param("ids") Collection<Long> ids);

    int insertMedia(HeritageMedia media);

    int updateMedia(HeritageMedia media);

    int deleteMedia(@Param("id") long id);
}
