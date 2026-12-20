package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.auth.JwtSessions;
import com.culturalheritage.dto.AccountStatusDTO;
import com.culturalheritage.dto.MerchantApplicationPageQueryDTO;
import com.culturalheritage.dto.MerchantApplicationReviewDTO;
import com.culturalheritage.dto.MerchantPageQueryDTO;
import com.culturalheritage.dto.MerchantUpdateDTO;
import com.culturalheritage.entity.MerchantApplication;
import com.culturalheritage.entity.SysRole;
import com.culturalheritage.entity.SysUser;
import com.culturalheritage.mapper.AccountMapper;
import com.culturalheritage.mapper.AdminAccessMapper;
import com.culturalheritage.mapper.MerchantAdminMapper;
import com.culturalheritage.mapper.projection.MerchantRecord;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.MerchantApplicationVO;
import com.culturalheritage.vo.MerchantVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理端商家入驻审批与商家账号管理。
 */
@Service
public class AdminMerchantService {
    private final LoginService login;
    private final AccountMapper accounts;
    private final AdminAccessMapper access;
    private final MerchantAdminMapper merchants;
    private final JwtSessions sessions;

    public AdminMerchantService(LoginService login, AccountMapper accounts, AdminAccessMapper access,
                                MerchantAdminMapper merchants, JwtSessions sessions) {
        this.login = login;
        this.accounts = accounts;
        this.access = access;
        this.merchants = merchants;
        this.sessions = sessions;
    }

    /**
     * 分页查询入驻申请及审批状态。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 认证名、电话、状态及分页条件
     * @return 申请分页
     */
    public PageResult applications(String header, MerchantApplicationPageQueryDTO query) {
        login.requireAdmin(header, "application:manage");
        MerchantApplicationPageQueryDTO request = query == null ? new MerchantApplicationPageQueryDTO() : query;
        String certificationName = AdminValues.text(request.getCertificationName(), 100);
        String contactPhone = AdminValues.text(request.getContactPhone(), 20);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1, 2);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<MerchantApplication> rows = merchants.findApplications(certificationName, contactPhone, status,
                AdminValues.offset(page, size), size);
        List<MerchantApplicationVO> records = new ArrayList<>();
        for (MerchantApplication row : rows) {
            records.add(ViewMapper.application(row));
        }
        return ViewMapper.page(merchants.countApplications(certificationName, contactPhone, status), records);
    }

    /**
     * 查看一张入驻申请详情。
     *
     * @param header 管理端 Bearer 请求头
     * @param applicationId 申请 ID
     * @return 申请详情
     */
    public MerchantApplicationVO application(String header, long applicationId) {
        login.requireAdmin(header, "application:manage");
        return ViewMapper.application(applicationOrThrow(applicationId));
    }

    /**
     * 审核待审入驻申请；通过时原子切换申请人的商家角色并保留其用户端会话。
     *
     * @param header 管理端 Bearer 请求头
     * @param applicationId 申请 ID
     * @param request 通过或拒绝及拒绝原因
     * @return 更新后的申请
     */
    @Transactional
    public MerchantApplicationVO review(String header, long applicationId, MerchantApplicationReviewDTO request) {
        AccountIdentity reviewer = login.requireAdmin(header, "application:manage");
        if (request == null) {
            throw AdminValues.bad("请填写审批结果");
        }
        int status = AdminValues.requiredEnum(request.getStatus(), 1, 2);
        String rejectReason = status == 2 ? AdminValues.required(request.getRejectReason(), 500) : null;
        MerchantApplication application = merchants.lockApplicationById(applicationId);
        if (application == null) {
            throw AdminValues.notFound("入驻申请");
        }
        if (!Integer.valueOf(0).equals(application.getStatus())) {
            throw AdminValues.conflict("该申请已处理");
        }
        if (reviewer.getId().equals(application.getUserId())) {
            throw AdminValues.conflict("不能审批本人的入驻申请");
        }
        if (status == 1) {
            SysUser patch = new SysUser();
            AccountIdentity applicant = accounts.findByIdForUpdate(application.getUserId());
            if (applicant == null || Integer.valueOf(1).equals(applicant.getIsDeleted())) {
                throw AdminValues.notFound("申请人账号");
            }
            if (!Integer.valueOf(2).equals(applicant.getAccountType())) {
                throw AdminValues.conflict("申请人当前不是普通用户");
            }
            SysRole merchantRole = access.findRoleByCode("MERCHANT");
            if (merchantRole == null || !Integer.valueOf(3).equals(merchantRole.getAccountType())
                    || !Integer.valueOf(1).equals(merchantRole.getStatus())) {
                throw AdminValues.conflict("商家默认角色不可用");
            }
            patch.setId(applicant.getId());
            patch.setRoleId(merchantRole.getId());
            access.updateUserProfile(patch);
        }
        LocalDateTime now = LocalDateTime.now(AdminValues.ZONE);
        int changed = merchants.updateApplicationReview(applicationId, status, reviewer.getId(), now, rejectReason);
        if (changed != 1) {
            throw AdminValues.conflict("该申请已处理");
        }
        return ViewMapper.application(applicationOrThrow(applicationId));
    }

    /**
     * 按账号条件分页查询商家。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 用户名、邮箱、真实姓名、状态和分页
     * @return 商家分页
     */
    public PageResult merchants(String header, MerchantPageQueryDTO query) {
        login.requireAdmin(header, "merchant:manage");
        MerchantPageQueryDTO request = query == null ? new MerchantPageQueryDTO() : query;
        String username = AdminValues.text(request.getUsername(), 50);
        String email = AdminValues.text(request.getEmail(), 128);
        String realName = AdminValues.text(request.getRealName(), 50);
        Integer status = AdminValues.optionalEnum(request.getStatus(), -1, 0, 1);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<MerchantRecord> rows = merchants.findMerchants(username, email, realName, status,
                AdminValues.offset(page, size), size);
        List<MerchantVO> records = new ArrayList<>();
        for (MerchantRecord row : rows) {
            records.add(ViewMapper.merchant(row, row.getCertificationName()));
        }
        return ViewMapper.page(merchants.countMerchants(username, email, realName, status), records);
    }

    /**
     * 查看指定商家的账号资料和最近认证名称。
     *
     * @param header 管理端 Bearer 请求头
     * @param merchantId 商家账号 ID
     * @return 商家资料
     */
    public MerchantVO merchant(String header, long merchantId) {
        login.requireAdmin(header, "merchant:manage");
        return merchantView(merchantRecord(merchantId));
    }

    /**
     * 按提交字段更新商家资料；调整角色还需 role:manage 并限定为启用的商家角色。
     *
     * @param header 管理端 Bearer 请求头
     * @param merchantId 商家账号 ID
     * @param request 待更新资料与可选角色
     * @return 更新后的商家资料
     */
    @Transactional
    public MerchantVO updateMerchant(String header, long merchantId, MerchantUpdateDTO request) {
        AccountIdentity operator = login.requireAdmin(header, "merchant:manage");
        MerchantRecord merchant = merchantRecord(merchantId);
        if (request == null || (request.getNickname() == null && request.getRealName() == null
                && request.getEmail() == null && request.getPhone() == null
                && request.getAvatarUrl() == null && request.getRoleId() == null)) {
            throw AdminValues.bad("请至少提交一个字段");
        }
        SysUser patch = new SysUser();
        patch.setId(merchantId);
        if (request.getNickname() != null) {
            patch.setNickname(optionalProfileText(request.getNickname(), 50, "昵称"));
        }
        if (request.getRealName() != null) {
            patch.setRealName(optionalProfileText(request.getRealName(), 50, "真实姓名"));
        }
        if (request.getAvatarUrl() != null) {
            patch.setAvatarUrl(AdminValues.required(request.getAvatarUrl(), 512));
        }
        if (request.getEmail() != null) {
            String email = AdminValues.email(request.getEmail());
            if (email == null) {
                throw AdminValues.bad("邮箱格式不正确");
            }
            if (access.countByEmail(email, merchantId) > 0) {
                throw AdminValues.conflict("邮箱已被使用");
            }
            patch.setEmail(email);
        }
        if (request.getPhone() != null) {
            String phone = AdminValues.phone(request.getPhone());
            if (phone == null) {
                throw AdminValues.bad("手机号格式不正确");
            }
            if (access.countByPhone(phone, merchantId) > 0) {
                throw AdminValues.conflict("手机号已被使用");
            }
            patch.setPhone(phone);
        }
        if (request.getRoleId() != null) {
            if (!login.hasPermission(operator, "role:manage")) {
                throw AdminValues.forbidden("调整商家角色需要 role:manage 权限");
            }
            SysRole role = access.findRoleById(AdminValues.id(request.getRoleId(), "角色 ID"));
            if (role == null || !Integer.valueOf(3).equals(role.getAccountType())
                    || !Integer.valueOf(1).equals(role.getStatus())) {
                throw AdminValues.conflict("目标角色必须是启用的商家角色");
            }
            patch.setRoleId(role.getId());
        }
        access.updateUserProfile(patch);
        return merchantView(merchantRecord(merchantId));
    }

    /**
     * 修改商家账号状态；停用后注销现有令牌并保留历史订单。
     *
     * @param header 管理端 Bearer 请求头
     * @param merchantId 商家账号 ID
     * @param request 目标状态
     * @return 更新后的商家资料
     */
    @Transactional
    public MerchantVO updateMerchantStatus(String header, long merchantId, AccountStatusDTO request) {
        login.requireAdmin(header, "merchant:manage");
        if (request == null) {
            throw AdminValues.bad("请填写目标状态");
        }
        int status = AdminValues.requiredEnum(request.getStatus(), -1, 0, 1);
        merchantRecord(merchantId);
        access.updateUserStatus(merchantId, status);
        if (status != 1) {
            sessions.revokeUser(merchantId);
        }
        return merchantView(merchantRecord(merchantId));
    }

    private MerchantApplication applicationOrThrow(long id) {
        MerchantApplication application = merchants.findApplicationById(id);
        if (application == null) {
            throw AdminValues.notFound("入驻申请");
        }
        return application;
    }

    private MerchantRecord merchantRecord(long id) {
        MerchantRecord merchant = merchants.findMerchantById(id);
        if (merchant == null) {
            throw AdminValues.notFound("商家");
        }
        return merchant;
    }

    private static MerchantVO merchantView(MerchantRecord merchant) {
        return ViewMapper.merchant(merchant, merchant.getCertificationName());
    }

    private static String optionalProfileText(String value, int max, String label) {
        String result = value.strip();
        if (result.length() > max) {
            throw AdminValues.bad(label + "过长");
        }
        return result;
    }
}
