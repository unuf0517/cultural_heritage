package com.culturalheritage.service;

import com.culturalheritage.dto.InheritorPageQueryDTO;
import com.culturalheritage.dto.InheritorSaveDTO;
import com.culturalheritage.dto.InheritorWorksUpdateDTO;
import com.culturalheritage.entity.HeritageWork;
import com.culturalheritage.entity.Inheritor;
import com.culturalheritage.mapper.HeritageAdminMapper;
import com.culturalheritage.mapper.InheritorAdminMapper;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.HeritageWorkVO;
import com.culturalheritage.vo.InheritorDetailVO;
import com.culturalheritage.vo.InheritorVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端传承人档案及代表作品关联维护。
 */
@Service
public class AdminInheritorService {
    private final LoginService login;
    private final InheritorAdminMapper inheritors;
    private final HeritageAdminMapper works;

    public AdminInheritorService(LoginService login, InheritorAdminMapper inheritors,
                                 HeritageAdminMapper works) {
        this.login = login;
        this.inheritors = inheritors;
        this.works = works;
    }

    /**
     * 按姓名、称号、地区分页查询传承人。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 查询条件
     * @return 传承人分页
     */
    public PageResult list(String header, InheritorPageQueryDTO query) {
        login.requireAdmin(header, "inheritor:manage");
        InheritorPageQueryDTO request = query == null ? new InheritorPageQueryDTO() : query;
        String name = AdminValues.text(request.getName(), 50);
        String title = AdminValues.text(request.getTitle(), 100);
        String region = AdminValues.text(request.getRegion(), 100);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<Inheritor> rows = inheritors.findInheritors(name, title, region,
                AdminValues.offset(page, size), size);
        List<InheritorVO> records = new ArrayList<>();
        for (Inheritor row : rows) {
            records.add(ViewMapper.inheritor(row));
        }
        return ViewMapper.page(inheritors.countInheritors(name, title, region), records);
    }

    /**
     * 查看传承人资料及已关联作品。
     *
     * @param header 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @return 传承人详情
     */
    public InheritorDetailVO detail(String header, long inheritorId) {
        login.requireAdmin(header, "inheritor:manage");
        return detailOf(inheritor(inheritorId));
    }

    /**
     * 新增传承人。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 传承人资料
     * @return 新传承人
     */
    @Transactional
    public InheritorVO create(String header, InheritorSaveDTO request) {
        login.requireAdmin(header, "inheritor:manage");
        Inheritor inheritor = new Inheritor();
        fill(inheritor, request);
        inheritor.setIsDeleted(0);
        inheritors.insertInheritor(inheritor);
        return ViewMapper.inheritor(inheritor(inheritor.getId()));
    }

    /**
     * 修改传承人基本资料，不修改作品关联。
     *
     * @param header 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @param request 传承人资料
     * @return 更新后的传承人
     */
    @Transactional
    public InheritorVO update(String header, long inheritorId, InheritorSaveDTO request) {
        login.requireAdmin(header, "inheritor:manage");
        inheritor(inheritorId);
        Inheritor inheritor = new Inheritor();
        inheritor.setId(inheritorId);
        fill(inheritor, request);
        inheritors.updateInheritor(inheritor);
        return ViewMapper.inheritor(inheritor(inheritorId));
    }

    /**
     * 软删除传承人并隐藏公开展示。
     *
     * @param header 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     */
    @Transactional
    public void delete(String header, long inheritorId) {
        login.requireAdmin(header, "inheritor:manage");
        inheritor(inheritorId);
        inheritors.softDeleteInheritor(inheritorId);
    }

    /**
     * 整体替换传承人与作品的多对多关联，空列表表示解除全部。
     *
     * @param header 管理端 Bearer 请求头
     * @param inheritorId 传承人 ID
     * @param request 完整作品 ID 列表
     * @return 更新后的传承人详情
     */
    @Transactional
    public InheritorDetailVO setWorks(String header, long inheritorId, InheritorWorksUpdateDTO request) {
        login.requireAdmin(header, "inheritor:manage");
        Inheritor inheritor = inheritor(inheritorId);
        if (request == null) {
            throw AdminValues.bad("请填写作品列表");
        }
        List<Long> workIds = AdminValues.ids(request.getWorkIds(), 100, true);
        if (!workIds.isEmpty() && works.findWorksByIds(workIds).size() != workIds.size()) {
            throw AdminValues.notFound("关联作品");
        }
        inheritors.deleteLinksByInheritorIds(List.of(inheritorId));
        if (!workIds.isEmpty()) {
            inheritors.insertLinks(inheritorId, workIds);
        }
        return detailOf(inheritor);
    }

    private Inheritor inheritor(long id) {
        Inheritor inheritor = inheritors.findInheritorById(id);
        if (inheritor == null) {
            throw AdminValues.notFound("传承人");
        }
        return inheritor;
    }

    private InheritorDetailVO detailOf(Inheritor inheritor) {
        InheritorVO base = ViewMapper.inheritor(inheritor);
        InheritorDetailVO detail = new InheritorDetailVO();
        detail.setId(base.getId());
        detail.setName(base.getName());
        detail.setTitle(base.getTitle());
        detail.setRegion(base.getRegion());
        detail.setAvatarUrl(base.getAvatarUrl());
        detail.setIntroduction(base.getIntroduction());
        detail.setCreatedAt(base.getCreatedAt());
        detail.setUpdatedAt(base.getUpdatedAt());
        List<Long> ids = inheritors.findWorkIdsByInheritorIds(List.of(inheritor.getId()));
        List<HeritageWorkVO> linked = new ArrayList<>();
        if (!ids.isEmpty()) {
            for (HeritageWork work : works.findWorksByIds(ids)) {
                linked.add(ViewMapper.work(work));
            }
        }
        detail.setWorks(linked);
        return detail;
    }

    private static void fill(Inheritor inheritor, InheritorSaveDTO request) {
        if (request == null) {
            throw AdminValues.bad("请填写传承人信息");
        }
        inheritor.setName(AdminValues.required(request.getName(), 50));
        inheritor.setTitle(AdminValues.text(request.getTitle(), 100));
        inheritor.setRegion(AdminValues.text(request.getRegion(), 100));
        inheritor.setAvatarUrl(AdminValues.text(request.getAvatarUrl(), 512));
        inheritor.setIntroduction(request.getIntroduction());
    }
}
