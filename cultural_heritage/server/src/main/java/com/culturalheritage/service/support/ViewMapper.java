package com.culturalheritage.service.support;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.entity.Activity;
import com.culturalheritage.entity.ActivityRegistration;
import com.culturalheritage.entity.AfterSale;
import com.culturalheritage.entity.Course;
import com.culturalheritage.entity.CourseChapter;
import com.culturalheritage.entity.HeritageMedia;
import com.culturalheritage.entity.HeritageWork;
import com.culturalheritage.entity.Inheritor;
import com.culturalheritage.entity.MerchantApplication;
import com.culturalheritage.entity.Product;
import com.culturalheritage.entity.ProductCategory;
import com.culturalheritage.entity.ProductReview;
import com.culturalheritage.entity.SysMenu;
import com.culturalheritage.entity.SysRole;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.LoginService;
import com.culturalheritage.vo.ActivityRegistrationVO;
import com.culturalheritage.vo.ActivityVO;
import com.culturalheritage.vo.AdminProductVO;
import com.culturalheritage.vo.AfterSaleVO;
import com.culturalheritage.vo.CourseChapterSummaryVO;
import com.culturalheritage.vo.CourseChapterVO;
import com.culturalheritage.vo.CourseDetailVO;
import com.culturalheritage.vo.CourseVO;
import com.culturalheritage.vo.HeritageMediaVO;
import com.culturalheritage.vo.HeritageWorkDetailVO;
import com.culturalheritage.vo.HeritageWorkVO;
import com.culturalheritage.vo.InheritorVO;
import com.culturalheritage.vo.MenuVO;
import com.culturalheritage.vo.MerchantApplicationVO;
import com.culturalheritage.vo.MerchantVO;
import com.culturalheritage.vo.ProductCategoryVO;
import com.culturalheritage.vo.ProductReviewVO;
import com.culturalheritage.vo.ProductVO;
import com.culturalheritage.vo.RoleVO;
import com.culturalheritage.vo.UserVO;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 将数据库实体统一转换为契约中的 VO，避免各 Service 重复拼装字段。
 */
public final class ViewMapper {
    private ViewMapper() {
    }

    public static UserVO user(AccountIdentity account) {
        return LoginService.toUser(account);
    }

    public static RoleVO role(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(String.valueOf(role.getId()));
        vo.setRoleCode(role.getRoleCode());
        vo.setName(role.getName());
        vo.setAccountType(role.getAccountType());
        vo.setStatus(role.getStatus());
        vo.setCreatedAt(AdminValues.apiTime(role.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(role.getUpdatedAt()));
        return vo;
    }

    public static MenuVO menu(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(String.valueOf(menu.getId()));
        vo.setParentId(menu.getParentId() == null ? null : String.valueOf(menu.getParentId()));
        vo.setMenuCode(menu.getMenuCode());
        vo.setName(menu.getName());
        vo.setMenuType(menu.getMenuType());
        vo.setRoutePath(menu.getRoutePath());
        vo.setPermissionCode(menu.getPermissionCode());
        vo.setSortOrder(menu.getSortOrder());
        vo.setStatus(menu.getStatus());
        return vo;
    }

    public static List<MenuVO> menuTree(List<SysMenu> menus) {
        List<MenuVO> all = new ArrayList<>();
        Map<String, List<MenuVO>> children = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            MenuVO vo = menu(menu);
            vo.setChildren(new ArrayList<>());
            all.add(vo);
            children.computeIfAbsent(vo.getParentId(), key -> new ArrayList<>()).add(vo);
        }
        for (MenuVO vo : all) {
            List<MenuVO> value = children.get(vo.getId());
            vo.setChildren(value == null ? new ArrayList<>() : value);
        }
        List<MenuVO> roots = children.get(null);
        return roots == null ? new ArrayList<>() : roots;
    }

    public static MerchantApplicationVO application(MerchantApplication application) {
        MerchantApplicationVO vo = new MerchantApplicationVO();
        vo.setId(String.valueOf(application.getId()));
        vo.setUserId(String.valueOf(application.getUserId()));
        vo.setCertificationName(application.getCertificationName());
        vo.setContactName(application.getContactName());
        vo.setContactPhone(application.getContactPhone());
        vo.setDescription(application.getDescription());
        vo.setCredentialUrls(JsonValues.stringList(application.getCredentialUrls()));
        vo.setCreatedAt(AdminValues.apiTime(application.getCreatedAt()));
        vo.setStatus(application.getStatus());
        vo.setReviewerId(application.getReviewerId() == null ? null : String.valueOf(application.getReviewerId()));
        vo.setReviewedAt(AdminValues.apiTime(application.getReviewedAt()));
        vo.setRejectReason(application.getRejectReason());
        return vo;
    }

    public static MerchantVO merchant(AccountIdentity account, String certificationName) {
        MerchantVO vo = new MerchantVO();
        vo.setId(String.valueOf(account.getId()));
        vo.setUsername(account.getUsername());
        vo.setRoleId(String.valueOf(account.getRoleId()));
        vo.setAccountType(account.getAccountType());
        vo.setStatus(account.getStatus());
        vo.setNickname(account.getNickname());
        vo.setRealName(account.getRealName());
        vo.setAvatarUrl(account.getAvatarUrl());
        vo.setEmail(account.getEmail());
        vo.setPhone(account.getPhone());
        vo.setGender(account.getGender());
        vo.setCreatedAt(AdminValues.apiTime(account.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(account.getUpdatedAt()));
        vo.setCertificationName(certificationName);
        return vo;
    }

    public static HeritageWorkVO work(HeritageWork work) {
        HeritageWorkVO vo = new HeritageWorkVO();
        vo.setId(String.valueOf(work.getId()));
        vo.setTitle(work.getTitle());
        vo.setCategory(work.getCategory());
        vo.setRegion(work.getRegion());
        vo.setSummary(work.getSummary());
        vo.setContent(work.getContent());
        vo.setCoverUrl(work.getCoverUrl());
        vo.setCreatedAt(AdminValues.apiTime(work.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(work.getUpdatedAt()));
        vo.setCreatedBy(String.valueOf(work.getCreatedBy()));
        vo.setStatus(work.getStatus());
        vo.setPublishedAt(AdminValues.apiTime(work.getPublishedAt()));
        return vo;
    }

    public static HeritageWorkDetailVO workDetail(HeritageWork work) {
        HeritageWorkDetailVO vo = new HeritageWorkDetailVO();
        copyWork(work, vo);
        return vo;
    }

    public static void copyWork(HeritageWork work, HeritageWorkVO vo) {
        vo.setId(String.valueOf(work.getId()));
        vo.setTitle(work.getTitle());
        vo.setCategory(work.getCategory());
        vo.setRegion(work.getRegion());
        vo.setSummary(work.getSummary());
        vo.setContent(work.getContent());
        vo.setCoverUrl(work.getCoverUrl());
        vo.setCreatedAt(AdminValues.apiTime(work.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(work.getUpdatedAt()));
        vo.setCreatedBy(String.valueOf(work.getCreatedBy()));
        vo.setStatus(work.getStatus());
        vo.setPublishedAt(AdminValues.apiTime(work.getPublishedAt()));
    }

    public static HeritageMediaVO media(HeritageMedia media) {
        HeritageMediaVO vo = new HeritageMediaVO();
        vo.setId(String.valueOf(media.getId()));
        vo.setWorkId(String.valueOf(media.getWorkId()));
        vo.setMediaType(media.getMediaType());
        vo.setFileUrl(media.getFileUrl());
        vo.setSortOrder(media.getSortOrder());
        return vo;
    }

    public static InheritorVO inheritor(Inheritor inheritor) {
        InheritorVO vo = new InheritorVO();
        vo.setId(String.valueOf(inheritor.getId()));
        vo.setName(inheritor.getName());
        vo.setTitle(inheritor.getTitle());
        vo.setRegion(inheritor.getRegion());
        vo.setAvatarUrl(inheritor.getAvatarUrl());
        vo.setIntroduction(inheritor.getIntroduction());
        vo.setCreatedAt(AdminValues.apiTime(inheritor.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(inheritor.getUpdatedAt()));
        return vo;
    }

    public static ActivityVO activity(Activity activity) {
        ActivityVO vo = new ActivityVO();
        vo.setId(String.valueOf(activity.getId()));
        vo.setTitle(activity.getTitle());
        vo.setActivityType(activity.getActivityType());
        vo.setStartAt(AdminValues.apiTime(activity.getStartAt()));
        vo.setEndAt(AdminValues.apiTime(activity.getEndAt()));
        vo.setCoverUrl(activity.getCoverUrl());
        vo.setLocation(activity.getLocation());
        vo.setDescription(activity.getDescription());
        vo.setStatus(activity.getStatus());
        vo.setCreatedAt(AdminValues.apiTime(activity.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(activity.getUpdatedAt()));
        return vo;
    }

    public static ActivityRegistrationVO registration(ActivityRegistration registration) {
        ActivityRegistrationVO vo = new ActivityRegistrationVO();
        vo.setId(String.valueOf(registration.getId()));
        vo.setUserId(String.valueOf(registration.getUserId()));
        vo.setActivityId(String.valueOf(registration.getActivityId()));
        vo.setContactName(registration.getContactName());
        vo.setContactPhone(registration.getContactPhone());
        vo.setReviewStatus(registration.getReviewStatus());
        vo.setCheckedInAt(AdminValues.apiTime(registration.getCheckedInAt()));
        vo.setCreatedAt(AdminValues.apiTime(registration.getCreatedAt()));
        return vo;
    }

    public static CourseVO course(Course course, long chapterCount) {
        CourseVO vo = new CourseVO();
        copyCourse(course, vo);
        vo.setChapterCount(Math.toIntExact(chapterCount));
        return vo;
    }

    public static void copyCourse(Course course, CourseVO vo) {
        vo.setId(String.valueOf(course.getId()));
        vo.setTitle(course.getTitle());
        vo.setDifficulty(course.getDifficulty());
        vo.setCoverUrl(course.getCoverUrl());
        vo.setIntroduction(course.getIntroduction());
        vo.setStatus(course.getStatus());
        vo.setCreatedAt(AdminValues.apiTime(course.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(course.getUpdatedAt()));
        vo.setCreatedBy(String.valueOf(course.getCreatedBy()));
    }

    public static CourseDetailVO courseDetail(Course course, long chapterCount) {
        CourseDetailVO vo = new CourseDetailVO();
        copyCourse(course, vo);
        vo.setChapterCount(Math.toIntExact(chapterCount));
        return vo;
    }

    public static CourseChapterSummaryVO chapterSummary(CourseChapter chapter) {
        CourseChapterSummaryVO vo = new CourseChapterSummaryVO();
        vo.setId(String.valueOf(chapter.getId()));
        vo.setCourseId(String.valueOf(chapter.getCourseId()));
        vo.setTitle(chapter.getTitle());
        vo.setSortOrder(chapter.getSortOrder());
        return vo;
    }

    public static CourseChapterVO chapter(CourseChapter chapter) {
        CourseChapterVO vo = new CourseChapterVO();
        vo.setId(String.valueOf(chapter.getId()));
        vo.setCourseId(String.valueOf(chapter.getCourseId()));
        vo.setTitle(chapter.getTitle());
        vo.setSortOrder(chapter.getSortOrder());
        vo.setContent(chapter.getContent());
        vo.setVideoUrl(chapter.getVideoUrl());
        vo.setCreatedAt(AdminValues.apiTime(chapter.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(chapter.getUpdatedAt()));
        return vo;
    }

    public static ProductCategoryVO category(ProductCategory category) {
        ProductCategoryVO vo = new ProductCategoryVO();
        vo.setId(String.valueOf(category.getId()));
        vo.setName(category.getName());
        vo.setStatus(category.getStatus());
        vo.setCreatedAt(AdminValues.apiTime(category.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(category.getUpdatedAt()));
        return vo;
    }

    public static ProductVO product(Product product, boolean available) {
        ProductVO vo = new ProductVO();
        copyProduct(product, vo, available);
        return vo;
    }

    public static AdminProductVO adminProduct(Product product, boolean available) {
        AdminProductVO vo = new AdminProductVO();
        copyProduct(product, vo, available);
        vo.setAuditRemark(product.getAuditRemark());
        return vo;
    }

    private static void copyProduct(Product product, ProductVO vo, boolean available) {
        vo.setId(String.valueOf(product.getId()));
        vo.setMerchantId(String.valueOf(product.getMerchantId()));
        vo.setCategoryId(String.valueOf(product.getCategoryId()));
        vo.setTitle(product.getTitle());
        vo.setSubtitle(product.getSubtitle());
        vo.setPrice(AdminValues.money(product.getPrice()));
        vo.setCoverUrl(product.getCoverUrl());
        vo.setImages(JsonValues.stringList(product.getImages()));
        vo.setDescription(product.getDescription());
        vo.setStock(product.getStock());
        vo.setStatus(product.getStatus());
        vo.setAuditStatus(product.getAuditStatus());
        vo.setAvailable(available);
        vo.setCreatedAt(AdminValues.apiTime(product.getCreatedAt()));
        vo.setUpdatedAt(AdminValues.apiTime(product.getUpdatedAt()));
    }

    public static AfterSaleVO afterSale(AfterSale afterSale) {
        AfterSaleVO vo = new AfterSaleVO();
        vo.setId(String.valueOf(afterSale.getId()));
        vo.setOrderId(String.valueOf(afterSale.getOrderId()));
        vo.setServiceType(afterSale.getServiceType());
        vo.setReason(afterSale.getReason());
        vo.setEvidenceUrls(JsonValues.stringList(afterSale.getEvidenceUrls()));
        vo.setReviewStatus(afterSale.getReviewStatus());
        vo.setReviewerId(afterSale.getReviewerId() == null ? null : String.valueOf(afterSale.getReviewerId()));
        vo.setReviewedAt(AdminValues.apiTime(afterSale.getReviewedAt()));
        vo.setRejectReason(afterSale.getRejectReason());
        vo.setRejectEvidenceUrls(JsonValues.stringList(afterSale.getRejectEvidenceUrls()));
        vo.setExchangeLogisticsNo(afterSale.getExchangeLogisticsNo());
        vo.setResolvedAt(AdminValues.apiTime(afterSale.getResolvedAt()));
        vo.setCreatedAt(AdminValues.apiTime(afterSale.getCreatedAt()));
        return vo;
    }

    public static ProductReviewVO review(ProductReview review, String orderNo, String productId) {
        ProductReviewVO vo = new ProductReviewVO();
        vo.setId(String.valueOf(review.getId()));
        vo.setOrderNo(orderNo);
        vo.setProductId(productId);
        vo.setRating(review.getRating());
        vo.setContent(review.getContent());
        vo.setCreatedAt(AdminValues.apiTime(review.getCreatedAt()));
        vo.setOrderItemId(String.valueOf(review.getOrderItemId()));
        return vo;
    }

    public static PageResult page(long total, List<?> records) {
        return new PageResult(total, records);
    }
}
