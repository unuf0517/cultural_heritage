package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.dto.AdminWorkPageQueryDTO;
import com.culturalheritage.dto.HeritageMediaSaveDTO;
import com.culturalheritage.dto.HeritageWorkSaveDTO;
import com.culturalheritage.dto.WorkStatusDTO;
import com.culturalheritage.entity.HeritageMedia;
import com.culturalheritage.entity.HeritageWork;
import com.culturalheritage.entity.Inheritor;
import com.culturalheritage.mapper.AccountMapper;
import com.culturalheritage.mapper.HeritageAdminMapper;
import com.culturalheritage.mapper.InheritorAdminMapper;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.HeritageMediaVO;
import com.culturalheritage.vo.HeritageWorkDetailVO;
import com.culturalheritage.vo.HeritageWorkVO;
import com.culturalheritage.vo.InheritorVO;
import com.culturalheritage.vo.WorkCreatorVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 管理端非遗作品、作品媒体及关联信息维护。
 */
@Service
public class AdminHeritageService {
    private static final Set<String> SORTS = Set.of("publishedAt", "createdAt", "title");
    private final LoginService login;
    private final HeritageAdminMapper works;
    private final InheritorAdminMapper inheritors;
    private final AccountMapper accounts;

    public AdminHeritageService(LoginService login, HeritageAdminMapper works,
                                InheritorAdminMapper inheritors, AccountMapper accounts) {
        this.login = login;
        this.works = works;
        this.inheritors = inheritors;
        this.accounts = accounts;
    }

    /**
     * 按标题、类别、地区、状态及创建区间分页查询作品。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 组合筛选、排序及分页条件
     * @return 作品分页
     */
    public PageResult list(String header, AdminWorkPageQueryDTO query) {
        login.requireAdmin(header, "work:manage");
        AdminWorkPageQueryDTO request = query == null ? new AdminWorkPageQueryDTO() : query;
        String keyword = AdminValues.text(request.getKeyword(), 200);
        String category = AdminValues.text(request.getCategory(), 50);
        String region = AdminValues.text(request.getRegion(), 100);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1, 2, 3);
        LocalDateTime from = AdminValues.databaseTime(request.getCreatedFrom());
        LocalDateTime to = AdminValues.databaseTime(request.getCreatedTo());
        if (from != null && to != null && !from.isBefore(to)) {
            throw AdminValues.bad("创建时间区间不合法");
        }
        String sort = request.getSort() == null ? null : AdminValues.text(request.getSort(), 20);
        if (sort != null && !SORTS.contains(sort)) {
            throw AdminValues.bad("排序字段不合法");
        }
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<HeritageWork> rows = works.findWorks(keyword, category, region, status, from, to, sort,
                AdminValues.offset(page, size), size);
        List<HeritageWorkVO> records = new ArrayList<>();
        for (HeritageWork work : rows) {
            records.add(ViewMapper.work(work));
        }
        return ViewMapper.page(works.countWorks(keyword, category, region, status, from, to), records);
    }

    /**
     * 查看后台作品详情、媒体、传承人和相关作品。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @return 作品详情
     */
    public HeritageWorkDetailVO detail(String header, long workId) {
        login.requireAdmin(header, "work:manage");
        HeritageWork work = work(workId);
        HeritageWorkDetailVO detail = ViewMapper.workDetail(work);
        List<HeritageMediaVO> media = new ArrayList<>();
        for (HeritageMedia item : works.findMediaByWorkIds(List.of(workId))) {
            media.add(ViewMapper.media(item));
        }
        detail.setMedia(media);
        List<InheritorVO> linked = new ArrayList<>();
        for (Inheritor inheritor : inheritors.findInheritorsByWorkId(workId)) {
            linked.add(ViewMapper.inheritor(inheritor));
        }
        detail.setInheritors(linked);
        WorkCreatorVO creator = new WorkCreatorVO();
        creator.setId(String.valueOf(work.getCreatedBy()));
        AccountIdentity account = accounts.findById(work.getCreatedBy());
        if (account != null) {
            creator.setNickname(account.getNickname());
        }
        detail.setCreator(creator);
        List<HeritageWorkVO> related = new ArrayList<>();
        for (HeritageWork item : works.findRelatedWorks(work.getCategory(), workId)) {
            related.add(ViewMapper.work(item));
        }
        detail.setRelatedWorks(related);
        return detail;
    }

    /**
     * 创建一份属于当前管理员的草稿作品。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 作品内容
     * @return 新作品
     */
    @Transactional
    public HeritageWorkVO create(String header, HeritageWorkSaveDTO request) {
        AccountIdentity admin = login.requireAdmin(header, "work:manage");
        HeritageWork work = new HeritageWork();
        fill(work, request);
        work.setStatus(0);
        work.setCreatedBy(admin.getId());
        work.setIsDeleted(0);
        works.insertWork(work);
        return ViewMapper.work(work(work.getId()));
    }

    /**
     * 修改未删除作品的基础信息。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param request 作品内容
     * @return 更新后的作品
     */
    @Transactional
    public HeritageWorkVO update(String header, long workId, HeritageWorkSaveDTO request) {
        login.requireAdmin(header, "work:manage");
        work(workId);
        HeritageWork work = new HeritageWork();
        work.setId(workId);
        fill(work, request);
        works.updateWork(work);
        return ViewMapper.work(work(workId));
    }

    /**
     * 软删除草稿或已下架作品。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     */
    @Transactional
    public void delete(String header, long workId) {
        login.requireAdmin(header, "work:manage");
        HeritageWork work = work(workId);
        if (work.getStatus() != 0 && work.getStatus() != 3) {
            throw AdminValues.conflict("只有草稿或已下架作品可以删除");
        }
        works.softDeleteWork(workId);
    }

    /**
     * 按状态机推进作品状态；发布时写入最近发布时间。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param request 目标状态
     * @return 更新后的作品
     */
    @Transactional
    public HeritageWorkVO status(String header, long workId, WorkStatusDTO request) {
        login.requireAdmin(header, "work:manage");
        if (request == null) {
            throw AdminValues.bad("请填写作品状态");
        }
        int target = AdminValues.requiredEnum(request.getStatus(), 0, 1, 2, 3);
        HeritageWork work = work(workId);
        int current = work.getStatus();
        boolean allowed = (current == 0 && (target == 1 || target == 2))
                || (current == 1 && (target == 0 || target == 2))
                || (current == 2 && target == 3);
        if (!allowed) {
            throw AdminValues.conflict("作品状态流转不合法");
        }
        LocalDateTime publishedAt = target == 2 ? LocalDateTime.now(AdminValues.ZONE) : null;
        if (works.updateWorkStatus(workId, target, publishedAt) != 1) {
            throw AdminValues.conflict("作品状态已变化");
        }
        return ViewMapper.work(work(workId));
    }

    /**
     * 为作品添加一条有序媒体记录。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param request 媒体类型、地址和排序
     * @return 新媒体
     */
    @Transactional
    public HeritageMediaVO addMedia(String header, long workId, HeritageMediaSaveDTO request) {
        login.requireAdmin(header, "work:manage");
        work(workId);
        if (request == null) {
            throw AdminValues.bad("请填写媒体信息");
        }
        HeritageMedia media = new HeritageMedia();
        media.setWorkId(workId);
        media.setMediaType(AdminValues.requiredEnum(request.getMediaType(), 1, 2, 3, 4));
        media.setFileUrl(AdminValues.required(request.getFileUrl(), 512));
        int order = request.getSortOrder() == null ? 0 : request.getSortOrder();
        if (order < 0) {
            throw AdminValues.bad("媒体排序不能为负数");
        }
        media.setSortOrder(order);
        works.insertMedia(media);
        return ViewMapper.media(works.findMediaByIds(List.of(media.getId())).get(0));
    }

    /**
     * 修改指定作品下的媒体，不能跨作品操作。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param mediaId 媒体 ID
     * @param request 新媒体信息
     * @return 更新后的媒体
     */
    @Transactional
    public HeritageMediaVO updateMedia(String header, long workId, long mediaId, HeritageMediaSaveDTO request) {
        login.requireAdmin(header, "work:manage");
        work(workId);
        if (request == null) {
            throw AdminValues.bad("请填写媒体信息");
        }
        HeritageMedia current = media(workId, mediaId);
        current.setMediaType(AdminValues.requiredEnum(request.getMediaType(), 1, 2, 3, 4));
        current.setFileUrl(AdminValues.required(request.getFileUrl(), 512));
        if (request.getSortOrder() != null) {
            if (request.getSortOrder() < 0) {
                throw AdminValues.bad("媒体排序不能为负数");
            }
            current.setSortOrder(request.getSortOrder());
        }
        works.updateMedia(current);
        return ViewMapper.media(works.findMediaByIds(List.of(mediaId)).get(0));
    }

    /**
     * 移除指定作品下的媒体记录。
     *
     * @param header 管理端 Bearer 请求头
     * @param workId 作品 ID
     * @param mediaId 媒体 ID
     */
    @Transactional
    public void deleteMedia(String header, long workId, long mediaId) {
        login.requireAdmin(header, "work:manage");
        work(workId);
        media(workId, mediaId);
        works.deleteMedia(mediaId);
    }

    private HeritageWork work(long id) {
        HeritageWork work = works.findWorkById(id);
        if (work == null) {
            throw AdminValues.notFound("作品");
        }
        return work;
    }

    private HeritageMedia media(long workId, long mediaId) {
        List<HeritageMedia> rows = works.findMediaByIds(List.of(mediaId));
        if (rows.isEmpty() || !Long.valueOf(workId).equals(rows.get(0).getWorkId())) {
            throw AdminValues.notFound("作品媒体");
        }
        return rows.get(0);
    }

    private static void fill(HeritageWork work, HeritageWorkSaveDTO request) {
        if (request == null) {
            throw AdminValues.bad("请填写作品信息");
        }
        work.setTitle(AdminValues.required(request.getTitle(), 200));
        work.setCategory(AdminValues.required(request.getCategory(), 50));
        work.setRegion(AdminValues.text(request.getRegion(), 100));
        work.setSummary(AdminValues.text(request.getSummary(), 500));
        work.setContent(request.getContent());
        work.setCoverUrl(AdminValues.text(request.getCoverUrl(), 512));
    }
}
