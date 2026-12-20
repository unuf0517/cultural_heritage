package com.culturalheritage.service;

import com.culturalheritage.dto.ReviewPageQueryDTO;
import com.culturalheritage.mapper.ReviewAdminMapper;
import com.culturalheritage.mapper.projection.ReviewRecord;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.ProductReviewVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端商品评价查询和软删除。
 */
@Service
public class AdminReviewService {
    private final LoginService login;
    private final ReviewAdminMapper reviews;

    public AdminReviewService(LoginService login, ReviewAdminMapper reviews) {
        this.login = login;
        this.reviews = reviews;
    }

    /**
     * 按订单号和评分分页查询未删除评价。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 筛选和分页条件
     * @return 评价分页
     */
    public PageResult list(String header, ReviewPageQueryDTO query) {
        login.requireAdmin(header, "review:read");
        ReviewPageQueryDTO request = query == null ? new ReviewPageQueryDTO() : query;
        String orderNo = AdminValues.text(request.getOrderNo(), 40);
        Integer rating = AdminValues.optionalEnum(request.getRating(), 1, 2, 3, 4, 5);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<ReviewRecord> rows = reviews.findReviews(orderNo, rating, AdminValues.offset(page, size), size);
        List<ProductReviewVO> records = new ArrayList<>();
        for (ReviewRecord row : rows) {
            records.add(ViewMapper.review(row, row.getOrderNo(), String.valueOf(row.getProductId())));
        }
        return ViewMapper.page(reviews.countReviews(orderNo, rating), records);
    }

    /**
     * 查看一条未删除商品评价及对应的订单明细。
     *
     * @param header 管理端 Bearer 请求头
     * @param reviewId 评价 ID
     * @return 评价详情
     */
    public ProductReviewVO detail(String header, long reviewId) {
        login.requireAdmin(header, "review:read");
        ReviewRecord row = review(reviewId);
        return ViewMapper.review(row, row.getOrderNo(), String.valueOf(row.getProductId()));
    }

    /**
     * 软删除违规评价，保留原始记录及每条订单明细一次评价的限制。
     *
     * @param header 管理端 Bearer 请求头
     * @param reviewId 评价 ID
     */
    @Transactional
    public void delete(String header, long reviewId) {
        login.requireAdmin(header, "review:delete");
        review(reviewId);
        if (reviews.softDeleteReview(reviewId) != 1) {
            throw AdminValues.conflict("评价状态已变化");
        }
    }

    private ReviewRecord review(long id) {
        ReviewRecord row = reviews.findReviewById(id);
        if (row == null) {
            throw AdminValues.notFound("评价");
        }
        return row;
    }
}
