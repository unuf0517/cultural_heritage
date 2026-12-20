package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.dto.AdminProductPageQueryDTO;
import com.culturalheritage.dto.CategoryStatusDTO;
import com.culturalheritage.dto.ProductAuditDTO;
import com.culturalheritage.dto.ProductCategoryPageQueryDTO;
import com.culturalheritage.dto.ProductCategorySaveDTO;
import com.culturalheritage.dto.ProductCreateDTO;
import com.culturalheritage.dto.ProductStatusDTO;
import com.culturalheritage.dto.ProductUpdateDTO;
import com.culturalheritage.dto.StockAdjustmentDTO;
import com.culturalheritage.entity.Product;
import com.culturalheritage.entity.ProductCategory;
import com.culturalheritage.mapper.AccountMapper;
import com.culturalheritage.mapper.ProductAdminMapper;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.JsonValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.AdminProductVO;
import com.culturalheritage.vo.ProductCategoryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 管理端商品分类、商品、审核及库存维护。
 */
@Service
public class AdminProductService {
    private final LoginService login;
    private final ProductAdminMapper products;
    private final AccountMapper accounts;

    public AdminProductService(LoginService login, ProductAdminMapper products, AccountMapper accounts) {
        this.login = login;
        this.products = products;
        this.accounts = accounts;
    }

    /**
     * 按名称和启用状态分页查询商品分类。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 查询条件
     * @return 分类分页
     */
    public PageResult categories(String header, ProductCategoryPageQueryDTO query) {
        login.requireAdmin(header, "category:manage");
        ProductCategoryPageQueryDTO request = query == null ? new ProductCategoryPageQueryDTO() : query;
        String name = AdminValues.text(request.getName(), 50);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<ProductCategory> rows = products.findCategories(name, status, AdminValues.offset(page, size), size);
        List<ProductCategoryVO> records = new ArrayList<>();
        for (ProductCategory row : rows) {
            records.add(ViewMapper.category(row));
        }
        return ViewMapper.page(products.countCategories(name, status), records);
    }

    /**
     * 查看指定未删除商品分类。
     *
     * @param header 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @return 分类信息
     */
    public ProductCategoryVO category(String header, long categoryId) {
        login.requireAdmin(header, "category:manage");
        return ViewMapper.category(category(categoryId));
    }

    /**
     * 新增分类，名称需要唯一。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 分类名称和启用状态
     * @return 新分类
     */
    @Transactional
    public ProductCategoryVO createCategory(String header, ProductCategorySaveDTO request) {
        login.requireAdmin(header, "category:manage");
        if (request == null) {
            throw AdminValues.bad("请填写分类信息");
        }
        String name = AdminValues.required(request.getName(), 50);
        ensureUniqueCategoryName(name, null);
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setStatus(request.getStatus() == null ? 1 : AdminValues.requiredEnum(request.getStatus(), 0, 1));
        category.setIsDeleted(0);
        products.insertCategory(category);
        return ViewMapper.category(category(category.getId()));
    }

    /**
     * 修改分类名称及可选启用状态。
     *
     * @param header 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @param request 分类名称和状态
     * @return 更新后的分类
     */
    @Transactional
    public ProductCategoryVO updateCategory(String header, long categoryId, ProductCategorySaveDTO request) {
        login.requireAdmin(header, "category:manage");
        ProductCategory current = category(categoryId);
        if (request == null) {
            throw AdminValues.bad("请填写分类信息");
        }
        String name = AdminValues.required(request.getName(), 50);
        ensureUniqueCategoryName(name, categoryId);
        current.setName(name);
        if (request.getStatus() != null) {
            current.setStatus(AdminValues.requiredEnum(request.getStatus(), 0, 1));
        }
        products.updateCategory(current);
        return ViewMapper.category(category(categoryId));
    }

    /**
     * 软删除分类；相关商品不再公开或结算。
     *
     * @param header 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     */
    @Transactional
    public void deleteCategory(String header, long categoryId) {
        login.requireAdmin(header, "category:manage");
        category(categoryId);
        products.softDeleteCategory(categoryId);
    }

    /**
     * 切换分类启用状态。
     *
     * @param header 管理端 Bearer 请求头
     * @param categoryId 分类 ID
     * @param request 目标状态
     * @return 更新后的分类
     */
    @Transactional
    public ProductCategoryVO categoryStatus(String header, long categoryId, CategoryStatusDTO request) {
        login.requireAdmin(header, "category:manage");
        int status = request == null ? -2 : AdminValues.requiredEnum(request.getStatus(), 0, 1);
        category(categoryId);
        products.updateCategoryStatus(categoryId, status);
        return ViewMapper.category(category(categoryId));
    }

    /**
     * 按标题、分类、上下架、审核状态及库存区间分页查询平台商品。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 组合筛选及分页条件
     * @return 商品分页
     */
    public PageResult list(String header, AdminProductPageQueryDTO query) {
        login.requireAdmin(header, "product:manage");
        AdminProductPageQueryDTO request = query == null ? new AdminProductPageQueryDTO() : query;
        String keyword = AdminValues.text(request.getKeyword(), 200);
        Long categoryId = request.getCategoryId() == null ? null
                : AdminValues.id(request.getCategoryId(), "分类 ID");
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1);
        Integer auditStatus = AdminValues.optionalEnum(request.getAuditStatus(), 0, 1, 2);
        Integer minStock = nonnegative(request.getMinStock(), "库存下限");
        Integer maxStock = nonnegative(request.getMaxStock(), "库存上限");
        if (minStock != null && maxStock != null && minStock > maxStock) {
            throw AdminValues.bad("库存区间不合法");
        }
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<Product> rows = products.findProducts(keyword, categoryId, status, auditStatus, minStock, maxStock,
                AdminValues.offset(page, size), size);
        Map<Long, Boolean> available = availability(rows);
        List<AdminProductVO> records = new ArrayList<>();
        for (Product row : rows) {
            records.add(ViewMapper.adminProduct(row, Boolean.TRUE.equals(available.get(row.getId()))));
        }
        return ViewMapper.page(products.countProducts(keyword, categoryId, status, auditStatus, minStock, maxStock),
                records);
    }

    /**
     * 查看单个商品的经营资料与审核意见。
     *
     * @param header 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @return 商品详情
     */
    public AdminProductVO detail(String header, long productId) {
        login.requireAdmin(header, "product:manage");
        return view(product(productId));
    }

    /**
     * 由当前管理员新增平台自营商品，初始下架且待审。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 商品内容与初始库存
     * @return 新商品
     */
    @Transactional
    public AdminProductVO create(String header, ProductCreateDTO request) {
        AccountIdentity admin = login.requireAdmin(header, "product:manage");
        if (request == null) {
            throw AdminValues.bad("请填写商品信息");
        }
        Product product = new Product();
        product.setMerchantId(admin.getId());
        fill(product, request);
        product.setStock(nonnegativeRequired(request.getStock()));
        product.setStatus(0);
        product.setAuditStatus(0);
        product.setAuditRemark(null);
        product.setIsDeleted(0);
        products.insertProduct(product);
        return view(product(product.getId()));
    }

    /**
     * 修改商品资料；展示字段或价格变化后下架并重新进入待审。
     *
     * @param header 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 商品资料
     * @return 更新后的商品
     */
    @Transactional
    public AdminProductVO update(String header, long productId, ProductUpdateDTO request) {
        login.requireAdmin(header, "product:manage");
        Product product = product(productId);
        if (request == null) {
            throw AdminValues.bad("请填写商品信息");
        }
        Long categoryId = AdminValues.id(request.getCategoryId(), "分类 ID");
        category(categoryId);
        String title = AdminValues.required(request.getTitle(), 200);
        BigDecimal price = AdminValues.price(request.getPrice());
        String subtitle = AdminValues.text(request.getSubtitle(), 255);
        String coverUrl = AdminValues.text(request.getCoverUrl(), 512);
        List<String> images = images(request.getImages());
        String description = request.getDescription();
        boolean changed = !Objects.equals(product.getCategoryId(), categoryId)
                || !Objects.equals(product.getTitle(), title)
                || !Objects.equals(product.getSubtitle(), subtitle)
                || product.getPrice().compareTo(price) != 0
                || !Objects.equals(product.getCoverUrl(), coverUrl)
                || !Objects.equals(JsonValues.stringList(product.getImages()), images)
                || !Objects.equals(product.getDescription(), description);
        product.setCategoryId(categoryId);
        product.setTitle(title);
        product.setSubtitle(subtitle);
        product.setPrice(price);
        product.setCoverUrl(coverUrl);
        product.setImages(JsonValues.stringList(images));
        product.setDescription(description);
        if (changed) {
            product.setStatus(0);
            product.setAuditStatus(0);
            product.setAuditRemark(null);
        }
        products.updateProduct(product);
        return view(product(productId));
    }

    /**
     * 软删除商品并同步下架，订单明细保留历史快照。
     *
     * @param header 管理端 Bearer 请求头
     * @param productId 商品 ID
     */
    @Transactional
    public void delete(String header, long productId) {
        login.requireAdmin(header, "product:manage");
        product(productId);
        products.softDeleteProduct(productId);
    }

    /**
     * 上架或下架商品；上架前检查审核、分类和经营账号状态。
     *
     * @param header 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 目标销售状态
     * @return 更新后的商品
     */
    @Transactional
    public AdminProductVO status(String header, long productId, ProductStatusDTO request) {
        login.requireAdmin(header, "product:manage");
        int status = request == null ? -2 : AdminValues.requiredEnum(request.getStatus(), 0, 1);
        Product product = product(productId);
        if (status == 1) {
            if (!Integer.valueOf(1).equals(product.getAuditStatus())) {
                throw AdminValues.conflict("商品尚未审核通过");
            }
            ProductCategory category = category(product.getCategoryId());
            if (!Integer.valueOf(1).equals(category.getStatus())) {
                throw AdminValues.conflict("商品分类未启用");
            }
            AccountIdentity owner = accounts.findById(product.getMerchantId());
            if (owner == null || !owner.isEnabled()
                    || !(Integer.valueOf(1).equals(owner.getAccountType())
                    || Integer.valueOf(3).equals(owner.getAccountType()))) {
                throw AdminValues.conflict("商品经营账号不可用");
            }
        }
        products.updateProductStatus(productId, status);
        return view(product(productId));
    }

    /**
     * 对待审商品执行通过或拒绝；通过上架需另调状态接口。
     *
     * @param header 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 审核结论及拒绝原因
     * @return 更新后的商品
     */
    @Transactional
    public AdminProductVO audit(String header, long productId, ProductAuditDTO request) {
        login.requireAdmin(header, "product:audit");
        if (request == null) {
            throw AdminValues.bad("请填写审核结论");
        }
        int auditStatus = AdminValues.requiredEnum(request.getAuditStatus(), 1, 2);
        Product product = product(productId);
        if (!Integer.valueOf(0).equals(product.getAuditStatus())) {
            throw AdminValues.conflict("商品当前不是待审状态");
        }
        String remark = auditStatus == 2 ? AdminValues.required(request.getAuditRemark(), 500) : null;
        products.auditProduct(productId, auditStatus, remark);
        return view(product(productId));
    }

    /**
     * 以非零整数增量原子调整库存，库存不足时拒绝。
     *
     * @param header 管理端 Bearer 请求头
     * @param productId 商品 ID
     * @param request 库存增量
     * @return 更新后的商品
     */
    @Transactional
    public AdminProductVO stock(String header, long productId, StockAdjustmentDTO request) {
        login.requireAdmin(header, "product:manage");
        if (request == null || request.getDelta() == null) {
            throw AdminValues.bad("请填写库存调整量");
        }
        if (request.getDelta() == 0) {
            throw AdminValues.bad("库存调整量不能为零");
        }
        Product product = products.lockProductById(productId);
        if (product == null) {
            throw AdminValues.notFound("商品");
        }
        long target = (long) product.getStock() + request.getDelta();
        if (target < 0) {
            throw AdminValues.conflict("库存不足");
        }
        if (target > Integer.MAX_VALUE) {
            throw AdminValues.bad("库存调整量过大");
        }
        products.updateProductStock(productId, (int) target);
        return view(product(productId));
    }

    private Product product(long id) {
        Product product = products.findProductById(id);
        if (product == null) {
            throw AdminValues.notFound("商品");
        }
        return product;
    }

    private ProductCategory category(long id) {
        ProductCategory category = products.findCategoryById(id);
        if (category == null) {
            throw AdminValues.notFound("商品分类");
        }
        return category;
    }

    private void ensureUniqueCategoryName(String name, Long excludeId) {
        ProductCategory existing = products.findCategoryByName(name);
        if (existing != null && !existing.getId().equals(excludeId)) {
            throw AdminValues.conflict("分类名称已存在");
        }
    }

    private AdminProductVO view(Product product) {
        Map<Long, Boolean> map = availability(List.of(product));
        return ViewMapper.adminProduct(product, Boolean.TRUE.equals(map.get(product.getId())));
    }

    private Map<Long, Boolean> availability(List<Product> rows) {
        Map<Long, Boolean> result = new HashMap<>();
        if (rows.isEmpty()) {
            return result;
        }
        Set<Long> categoryIds = new HashSet<>();
        Set<Long> ownerIds = new HashSet<>();
        for (Product row : rows) {
            categoryIds.add(row.getCategoryId());
            ownerIds.add(row.getMerchantId());
        }
        Map<Long, ProductCategory> categories = new HashMap<>();
        for (ProductCategory category : products.findCategoriesByIds(categoryIds)) {
            categories.put(category.getId(), category);
        }
        Map<Long, AccountIdentity> owners = new HashMap<>();
        for (AccountIdentity account : accounts.findByIds(ownerIds)) {
            owners.put(account.getId(), account);
        }
        for (Product row : rows) {
            ProductCategory category = categories.get(row.getCategoryId());
            AccountIdentity owner = owners.get(row.getMerchantId());
            boolean okCategory = category != null && Integer.valueOf(0).equals(category.getIsDeleted())
                    && Integer.valueOf(1).equals(category.getStatus());
            boolean okOwner = owner != null && owner.isEnabled()
                    && (Integer.valueOf(1).equals(owner.getAccountType())
                    || Integer.valueOf(3).equals(owner.getAccountType()));
            result.put(row.getId(), Integer.valueOf(0).equals(row.getIsDeleted())
                    && Integer.valueOf(1).equals(row.getStatus())
                    && Integer.valueOf(1).equals(row.getAuditStatus())
                    && row.getStock() != null && row.getStock() > 0 && okCategory && okOwner);
        }
        return result;
    }

    private void fill(Product product, ProductCreateDTO request) {
        product.setCategoryId(AdminValues.id(request.getCategoryId(), "分类 ID"));
        category(product.getCategoryId());
        product.setTitle(AdminValues.required(request.getTitle(), 200));
        product.setSubtitle(AdminValues.text(request.getSubtitle(), 255));
        product.setPrice(AdminValues.price(request.getPrice()));
        product.setCoverUrl(AdminValues.text(request.getCoverUrl(), 512));
        product.setImages(JsonValues.stringList(images(request.getImages())));
        product.setDescription(request.getDescription());
    }

    private static List<String> images(List<String> values) {
        if (values == null) {
            return null;
        }
        if (values.size() > 10) {
            throw AdminValues.bad("商品图片最多 10 张");
        }
        List<String> result = new ArrayList<>();
        for (String value : values) {
            result.add(AdminValues.required(value, 512));
        }
        return result;
    }

    private static Integer nonnegative(Integer value, String label) {
        if (value != null && value < 0) {
            throw AdminValues.bad(label + "不能为负数");
        }
        return value;
    }

    private static int nonnegativeRequired(Integer value) {
        if (value == null || value < 0) {
            throw AdminValues.bad("库存必须为非负整数");
        }
        return value;
    }
}
