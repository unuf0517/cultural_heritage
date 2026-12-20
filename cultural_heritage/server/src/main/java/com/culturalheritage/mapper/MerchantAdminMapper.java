package com.culturalheritage.mapper;

import com.culturalheritage.entity.MerchantApplication;
import com.culturalheritage.mapper.projection.MerchantRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/** 管理端商家入驻审批和商家账号查询。 */
@Mapper
public interface MerchantAdminMapper {
    List<MerchantApplication> findApplications(@Param("certificationName") String certificationName,
                                                @Param("contactPhone") String contactPhone,
                                                @Param("status") Integer status,
                                                @Param("offset") int offset,
                                                @Param("pageSize") int pageSize);

    long countApplications(@Param("certificationName") String certificationName,
                           @Param("contactPhone") String contactPhone,
                           @Param("status") Integer status);

    MerchantApplication findApplicationById(@Param("id") long id);

    MerchantApplication lockApplicationById(@Param("id") long id);

    int updateApplicationReview(@Param("id") long id, @Param("status") int status,
                                @Param("reviewerId") long reviewerId,
                                @Param("reviewedAt") LocalDateTime reviewedAt,
                                @Param("rejectReason") String rejectReason);

    List<MerchantRecord> findMerchants(@Param("username") String username,
                                       @Param("email") String email,
                                       @Param("realName") String realName,
                                       @Param("status") Integer status,
                                       @Param("offset") int offset,
                                       @Param("pageSize") int pageSize);

    long countMerchants(@Param("username") String username,
                        @Param("email") String email,
                        @Param("realName") String realName,
                        @Param("status") Integer status);

    MerchantRecord findMerchantById(@Param("id") long id);
}
