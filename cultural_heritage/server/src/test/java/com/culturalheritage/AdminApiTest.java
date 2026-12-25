package com.culturalheritage;

import com.culturalheritage.auth.JwtSessions;
import com.culturalheritage.auth.SessionArea;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 管理端接口的端到端回归测试，使用隔离 H2 数据库和实际控制层路径。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:admin_api;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AdminApiTest {
    private static final String[] PERMISSIONS = {
            "work:manage", "inheritor:manage", "activity:manage", "registration:manage",
            "course:manage", "chapter:manage", "category:manage", "product:manage", "product:audit",
            "order:manage", "order:ship", "after-sale:review", "review:read", "review:delete",
            "application:manage", "merchant:manage", "user:manage", "role:manage",
            "dashboard:read", "dashboard:overview"
    };
    private static final String PASSWORD = "test-password";

    @Autowired JdbcTemplate db;
    @Autowired JwtSessions sessions;
    @LocalServerPort int port;
    final HttpClient http = HttpClient.newHttpClient();
    final JsonMapper json = JsonMapper.builder().build();
    final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder(4);
    String passwordHash;

    @DynamicPropertySource
    static void signingKey(DynamicPropertyRegistry registry) {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String encoded = Base64.getEncoder().encodeToString(key);
        registry.add("heritage.auth.jwt-secret", () -> encoded);
    }

    @BeforeAll
    void schema() throws Exception {
        passwordHash = passwords.encode(PASSWORD);
        Path file = Path.of("../../sql/schema.sql");
        if (!Files.exists(file)) {
            file = Path.of("sql/schema.sql");
        }
        String sql = Files.readString(file, StandardCharsets.UTF_8);
        sql = sql.replaceAll(" CHARACTER SET \\w+ COLLATE \\w+", "")
                .replaceAll(" COLLATE \\w+", "")
                .replace("NULL DEFAULT NULL", "DEFAULT NULL")
                .replaceAll(" ON UPDATE CURRENT_TIMESTAMP", "")
                .replaceAll(" USING BTREE", "")
                .replaceAll("\\) ENGINE = InnoDB[^;]*;", ");")
                .replaceAll("(?m)^\\s*(?:CONSTRAINT `[^`]+` CHECK .*|CHECK .*)\\s*,?\\s*$", "")
                .replaceAll(",\\s*\\n\\)", "\n)")
                .replaceAll("(?i)\\bjson\\b", "text");
        try (Connection connection = db.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection,
                    new EncodedResource(new ByteArrayResource(sql.getBytes(StandardCharsets.UTF_8)),
                            StandardCharsets.UTF_8));
        }
    }

    @BeforeEach
    void fixtures() {
        db.execute("SET REFERENTIAL_INTEGRITY FALSE");
        List<String> tables = db.queryForList(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = CURRENT_SCHEMA "
                        + "AND TABLE_TYPE = 'BASE TABLE'", String.class);
        for (String table : tables) {
            db.execute("TRUNCATE TABLE \"" + table + "\"");
        }
        db.execute("SET REFERENTIAL_INTEGRITY TRUE");
        db.update("INSERT INTO sys_role (id, role_code, name, account_type, status) VALUES (?,?,?,?,?)",
                101L, "ADMIN", "系统管理员", 1, 1);
        db.update("INSERT INTO sys_role (id, role_code, name, account_type, status) VALUES (?,?,?,?,?)",
                102L, "USER", "普通用户", 2, 1);
        db.update("INSERT INTO sys_role (id, role_code, name, account_type, status) VALUES (?,?,?,?,?)",
                103L, "MERCHANT", "商家", 3, 1);
        for (int i = 0; i < PERMISSIONS.length; i++) {
            db.update("INSERT INTO sys_menu (id, parent_id, menu_code, name, menu_type, route_path, "
                            + "permission_code, sort_order, status) VALUES (?,?,?,?,?,?,?,?,?)",
                    100L + i, null, "menu_" + i, PERMISSIONS[i], 2, "/" + i, PERMISSIONS[i], i, 1);
            db.update("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (?,?)", 101L, 100L + i);
        }
        insertUser(1L, 101L, "admin", "admin@example.com", "13800000001", 1);
        insertUser(2L, 101L, "admin2", "admin2@example.com", "13800000002", 1);
        insertUser(3L, 102L, "reader", "reader@example.com", "13800000003", 1);
        insertUser(4L, 103L, "seller", "seller@example.com", "13800000004", 1);
    }

    private void insertUser(long id, long roleId, String username, String email, String phone, int status) {
        db.update("INSERT INTO sys_user (id, role_id, username, password_hash, email, phone, gender, "
                        + "status, is_deleted) VALUES (?,?,?,?,?,?,?,?,?)",
                id, roleId, username, passwordHash, email, phone, 0, status, 0);
    }

    @Test
    void accessAndProfileEndpointsWork() throws Exception {
        String admin = token(1L, SessionArea.ADMIN);
        assertEquals(401, get("/admin/profile", null).statusCode());
        assertEquals(403, get("/admin/users", token(3L, SessionArea.USER)).statusCode());
        assertTrue(success(get("/admin/menus/me", admin)).isArray());
        assertTrue(success(get("/admin/menus", admin)).size() >= PERMISSIONS.length);
        success(get("/admin/profile", admin));

        assertEquals("root-updated", success(put("/admin/profile", "{\"nickname\":\"root-updated\"}",
                admin)).get("nickname").asString());
        assertEquals("/src/avatar.png", success(put("/admin/profile/avatar",
                "{\"avatarUrl\":\"/src/avatar.png\"}", admin)).get("avatarUrl").asString());

        String second = token(2L, SessionArea.ADMIN);
        assertEquals(200, put("/admin/profile/password",
                "{\"oldPassword\":\"test-password\",\"newPassword\":\"new-test-password\","
                        + "\"confirmPassword\":\"new-test-password\"}", second).statusCode());
        assertEquals(401, get("/admin/profile", second).statusCode());

        JsonNode roles = success(get("/admin/roles?page=1&pageSize=10", admin));
        assertTrue(roles.get("total").asInt() >= 3);
        String roleId = success(post("/admin/roles",
                "{\"roleCode\":\"TEMP_STAFF\",\"name\":\"临时角色\",\"accountType\":3}",
                admin)).get("id").asString();
        assertTrue(success(get("/admin/roles/" + roleId + "/menus", admin)).isArray());
        assertEquals(200, put("/admin/roles/" + roleId + "/menus", "{\"menuIds\":[\"100\",\"101\"]}",
                admin).statusCode());
        assertEquals(2, success(get("/admin/roles/" + roleId + "/menus", admin)).size());

        JsonNode users = success(get("/admin/users?accountType=2&username=rea", admin));
        assertEquals(1, users.get("total").asInt());
        String userId = success(post("/admin/users",
                "{\"username\":\"newreader\",\"password\":\"new-test-password\","
                        + "\"email\":\"newreader@example.com\",\"phone\":\"13800000099\"}",
                admin)).get("id").asString();
        assertEquals("newreader", success(get("/admin/users/" + userId, admin)).get("username").asString());
        assertEquals(0, success(put("/admin/users/" + userId + "/status", "{\"status\":0}", admin))
                .get("status").asInt());

        db.update("INSERT INTO sys_role (id, role_code, name, account_type, status) VALUES (105,'NONE','无权限',1,1)");
        insertUser(6L, 105L, "limited", "limited@example.com", "13800000006", 1);
        assertEquals(403, get("/admin/users", token(6L, SessionArea.ADMIN)).statusCode());
    }

    @Test
    void merchantFlowCoversAllMerchantAdminEndpoints() throws Exception {
        String admin = token(1L, SessionArea.ADMIN);
        insertUser(5L, 102L, "applicant", "applicant@example.com", "13800000005", 1);
        insertUser(6L, 102L, "rejected", "rejected@example.com", "13800000006", 1);
        db.update("UPDATE sys_user SET real_name='申请人' WHERE id=5");
        db.update("INSERT INTO merchant_application (id,user_id,certification_name,contact_name,contact_phone,"
                        + "description,credential_urls,status,created_at) VALUES (501,5,'青花工坊','陈一',"
                        + "'13800000005','手作','[\"/api/v1/files/1\"]',0,CURRENT_TIMESTAMP)");
        db.update("INSERT INTO merchant_application (id,user_id,certification_name,contact_name,contact_phone,"
                        + "status,created_at) VALUES (502,6,'拒绝商户','周二','13800000006',0,CURRENT_TIMESTAMP)");

        assertTrue(success(get("/admin/merchant-applications?status=0", admin)).get("total").asInt() >= 2);
        assertEquals("青花工坊", success(get("/admin/merchant-applications/501", admin))
                .get("certificationName").asString());
        assertEquals(1, success(put("/admin/merchant-applications/501/review",
                "{\"status\":1}", admin)).get("status").asInt());
        assertEquals(103L, db.queryForObject("SELECT role_id FROM sys_user WHERE id=5", Long.class));
        assertEquals(2, success(put("/admin/merchant-applications/502/review",
                "{\"status\":2,\"rejectReason\":\"材料不清晰\"}", admin)).get("status").asInt());
        assertEquals(102L, db.queryForObject("SELECT role_id FROM sys_user WHERE id=6", Long.class));

        assertTrue(success(get("/admin/merchants?realName=申请", admin)).get("total").asInt() >= 1);
        assertEquals("青花工坊", success(get("/admin/merchants/5", admin))
                .get("certificationName").asString());
        assertEquals("商家改名", success(put("/admin/merchants/5",
                "{\"nickname\":\"商家改名\",\"roleId\":\"103\"}", admin)).get("nickname").asString());
        assertEquals(0, success(put("/admin/merchants/5/status", "{\"status\":0}", admin))
                .get("status").asInt());
    }

    @Test
    void heritageAndInheritorEndpointsWork() throws Exception {
        String admin = token(1L, SessionArea.ADMIN);
        String workId = success(post("/admin/works",
                "{\"title\":\"青花瓷\",\"category\":\"传统技艺\",\"region\":\"景德镇\","
                        + "\"summary\":\"摘要\",\"content\":\"正文\"}", admin)).get("id").asString();
        assertTrue(success(get("/admin/works?keyword=青花&sort=title&page=1&pageSize=10", admin))
                .get("total").asInt() >= 1);
        assertEquals("青花瓷", success(get("/admin/works/" + workId, admin)).get("title").asString());
        assertEquals("青花瓷新", success(put("/admin/works/" + workId,
                "{\"title\":\"青花瓷新\",\"category\":\"传统技艺\"}", admin)).get("title").asString());
        String mediaId = success(post("/admin/works/" + workId + "/media",
                "{\"mediaType\":1,\"fileUrl\":\"/media/a.png\",\"sortOrder\":1}", admin)).get("id").asString();
        assertEquals(2, success(put("/admin/works/" + workId + "/media/" + mediaId,
                "{\"mediaType\":1,\"fileUrl\":\"/media/b.png\",\"sortOrder\":2}", admin)).get("sortOrder").asInt());
        assertEquals(1, success(get("/admin/works/" + workId, admin)).get("media").size());
        assertEquals(200, delete("/admin/works/" + workId + "/media/" + mediaId, admin).statusCode());
        assertEquals(1, success(put("/admin/works/" + workId + "/status", "{\"status\":1}", admin)).get("status").asInt());
        assertEquals(2, success(put("/admin/works/" + workId + "/status", "{\"status\":2}", admin)).get("status").asInt());
        assertNotNull(success(get("/admin/works/" + workId, admin)).get("publishedAt").asString());
        assertEquals(3, success(put("/admin/works/" + workId + "/status", "{\"status\":3}", admin)).get("status").asInt());
        assertEquals(200, delete("/admin/works/" + workId, admin).statusCode());
        assertEquals(404, get("/admin/works/" + workId, admin).statusCode());

        db.update("INSERT INTO heritage_work (id,title,category,status,created_by,is_deleted) "
                + "VALUES (301,'关联作品','传统技艺',2,1,0)");
        String inheritorId = success(post("/admin/inheritors",
                "{\"name\":\"张师傅\",\"title\":\"传承人\",\"region\":\"景德镇\"}", admin)).get("id").asString();
        assertTrue(success(get("/admin/inheritors?name=张", admin)).get("total").asInt() >= 1);
        assertEquals("张师傅", success(get("/admin/inheritors/" + inheritorId, admin)).get("name").asString());
        assertEquals("张大师", success(put("/admin/inheritors/" + inheritorId,
                "{\"name\":\"张师傅\",\"title\":\"张大师\"}", admin)).get("title").asString());
        assertEquals(1, success(put("/admin/inheritors/" + inheritorId + "/works",
                "{\"workIds\":[\"301\"]}", admin)).get("works").size());
        assertEquals(200, delete("/admin/inheritors/" + inheritorId, admin).statusCode());
    }

    @Test
    void activityAndCourseEndpointsWork() throws Exception {
        String admin = token(1L, SessionArea.ADMIN);
        LocalDateTime start = LocalDateTime.now(ZoneId.of("Asia/Shanghai")).plusDays(1).withNano(0);
        LocalDateTime end = start.plusHours(2);
        String activityBody = "{\"title\":\"陶艺体验\",\"activityType\":1,\"startAt\":\"" + start
                + "+08:00\",\"endAt\":\"" + end + "+08:00\"}";
        String activityId = success(post("/admin/activities", activityBody, admin)).get("id").asString();
        assertTrue(success(get("/admin/activities?keyword=陶艺", admin)).get("total").asInt() >= 1);
        assertEquals("陶艺体验日", success(put("/admin/activities/" + activityId,
                activityBody.replace("陶艺体验", "陶艺体验日"), admin)).get("title").asString());
        db.update("INSERT INTO activity_registration (id,activity_id,user_id,contact_name,contact_phone,"
                + "review_status) VALUES (601,?,3,'读者','13800000003',0)", Long.valueOf(activityId));
        assertEquals(1, success(put("/admin/activities/" + activityId + "/status",
                "{\"status\":1}", admin)).get("status").asInt());
        assertEquals(2, success(put("/admin/activities/" + activityId + "/status",
                "{\"status\":2}", admin)).get("status").asInt());
        assertTrue(success(get("/admin/activities/" + activityId + "/registrations?reviewStatus=0", admin))
                .get("total").asInt() >= 1);
        assertEquals(1, success(put("/admin/registrations/601/review", "{\"reviewStatus\":1}", admin))
                .get("reviewStatus").asInt());
        assertTrue(success(post("/admin/registrations/601/check-in", null, admin))
                .get("checkedInAt").asString().length() > 0);
        assertEquals(200, post("/admin/registrations/601/check-in", null, admin).statusCode());
        assertEquals(3, success(put("/admin/activities/" + activityId + "/status", "{\"status\":3}", admin))
                .get("status").asInt());
        assertEquals(200, delete("/admin/activities/" + activityId, admin).statusCode());

        String courseId = success(post("/admin/courses",
                "{\"title\":\"拉坯入门\",\"difficulty\":1}", admin)).get("id").asString();
        assertTrue(success(get("/admin/courses?keyword=拉坯", admin)).get("total").asInt() >= 1);
        assertEquals("拉坯入门", success(get("/admin/courses/" + courseId, admin)).get("title").asString());
        assertEquals("拉坯入门课", success(put("/admin/courses/" + courseId,
                "{\"title\":\"拉坯入门课\",\"difficulty\":2}", admin)).get("title").asString());
        assertEquals(1, success(put("/admin/courses/" + courseId + "/status", "{\"status\":1}", admin))
                .get("status").asInt());
        String chapterId = success(post("/admin/courses/" + courseId + "/chapters",
                "{\"title\":\"第一章\",\"sortOrder\":1,\"content\":\"图文\",\"videoUrl\":\"/v/1.mp4\"}", admin))
                .get("id").asString();
        assertEquals(1, success(get("/admin/courses/" + courseId + "/chapters?page=1&pageSize=10", admin))
                .get("total").asInt());
        assertEquals("第一章", success(get("/admin/courses/" + courseId + "/chapters/" + chapterId, admin))
                .get("title").asString());
        assertEquals("第一章改", success(put("/admin/courses/" + courseId + "/chapters/" + chapterId,
                "{\"title\":\"第一章改\",\"sortOrder\":2,\"content\":\"新图文\"}", admin)).get("title").asString());
        assertEquals(200, delete("/admin/courses/" + courseId + "/chapters/" + chapterId, admin).statusCode());
        assertEquals(0, success(put("/admin/courses/" + courseId + "/status", "{\"status\":0}", admin))
                .get("status").asInt());
        assertEquals(200, delete("/admin/courses/" + courseId, admin).statusCode());
    }

    @Test
    void publicProductCategoriesExcludeDisabledAndDeletedRows() throws Exception {
        String path = "/app/product-categories";
        JsonNode empty = success(get(path, null));
        assertTrue(empty.isArray());
        assertEquals(0, empty.size());

        db.update("INSERT INTO product_category (id, name, status, is_deleted) VALUES "
                + "(20, '织锦', 1, 0), (10, '陶瓷', 1, 0), (30, '已停用', 0, 0), (40, '已删除', 1, 1)");

        JsonNode categories = success(get(path, null));
        assertEquals(2, categories.size());
        JsonNode first = categories.get(0);
        assertTrue(first.get("id").isString());
        assertEquals("10", first.get("id").asString());
        assertEquals("陶瓷", first.get("name").asString());
        assertEquals(1, first.get("status").asInt());
        assertTrue(first.get("createdAt").asString().endsWith("+08:00"));
        assertTrue(first.get("updatedAt").asString().endsWith("+08:00"));
        assertEquals("20", categories.get(1).get("id").asString());
    }

    @Test
    void productEndpointsWork() throws Exception {
        String admin = token(1L, SessionArea.ADMIN);
        String categoryId = success(post("/admin/product-categories", "{\"name\":\"瓷器\"}", admin))
                .get("id").asString();
        assertTrue(success(get("/admin/product-categories?name=瓷", admin)).get("total").asInt() >= 1);
        assertEquals("瓷器", success(get("/admin/product-categories/" + categoryId, admin)).get("name").asString());
        assertEquals("陶瓷器", success(put("/admin/product-categories/" + categoryId,
                "{\"name\":\"陶瓷器\",\"status\":1}", admin)).get("name").asString());
        assertEquals(0, success(put("/admin/product-categories/" + categoryId + "/status",
                "{\"status\":0}", admin)).get("status").asInt());
        assertEquals(1, success(put("/admin/product-categories/" + categoryId + "/status",
                "{\"status\":1}", admin)).get("status").asInt());

        String productBody = "{\"categoryId\":\"" + categoryId + "\",\"title\":\"青花杯\","
                + "\"price\":\"128.00\",\"stock\":10,\"images\":[\"/img/a.png\"]}";
        String productId = success(post("/admin/products", productBody, admin)).get("id").asString();
        assertTrue(success(get("/admin/products?categoryId=" + categoryId + "&minStock=0&maxStock=20", admin))
                .get("total").asInt() >= 1);
        assertEquals("青花杯", success(get("/admin/products/" + productId, admin)).get("title").asString());
        assertEquals(1, success(put("/admin/products/" + productId + "/audit", "{\"auditStatus\":1}", admin))
                .get("auditStatus").asInt());
        assertEquals(1, success(put("/admin/products/" + productId + "/status", "{\"status\":1}", admin))
                .get("status").asInt());
        assertEquals(15, success(post("/admin/products/" + productId + "/stock-adjustments",
                "{\"delta\":5}", admin)).get("stock").asInt());
        String updateBody = "{\"categoryId\":\"" + categoryId + "\",\"title\":\"青花瓷杯\","
                + "\"price\":\"138.00\",\"images\":[\"/img/b.png\"]}";
        assertEquals(0, success(put("/admin/products/" + productId, updateBody, admin)).get("auditStatus").asInt());
        assertEquals(2, success(put("/admin/products/" + productId + "/audit",
                "{\"auditStatus\":2,\"auditRemark\":\"图片不清晰\"}", admin)).get("auditStatus").asInt());
        assertEquals(200, delete("/admin/products/" + productId, admin).statusCode());
        assertEquals(200, delete("/admin/product-categories/" + categoryId, admin).statusCode());
    }

    @Test
    void orderReviewAndDashboardEndpointsWork() throws Exception {
        String admin = token(1L, SessionArea.ADMIN);
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai")).withNano(0);
        db.update("INSERT INTO product_category (id,name,status,is_deleted) VALUES (901,'测试分类',1,0)");
        db.update("INSERT INTO product (id,category_id,merchant_id,title,price,stock,status,audit_status,"
                + "is_deleted) VALUES (902,901,4,'测试商品',100.00,5,1,1,0)");
        insertOrder(501, "ORDER-A", 3, 4, 1, "100.00", 0, now, null);
        insertOrder(502, "ORDER-B", 3, 4, 3, "200.00", 0, now, now);
        db.update("INSERT INTO order_item (id,order_id,product_id,product_title,unit_price,quantity) "
                + "VALUES (801,501,902,'测试商品',100.00,1)");
        db.update("INSERT INTO order_item (id,order_id,product_id,product_title,unit_price,quantity) "
                + "VALUES (802,502,902,'测试商品',200.00,1)");
        db.update("INSERT INTO product_review (id,order_item_id,rating,content,is_deleted) "
                + "VALUES (901,802,5,'很好',0)");
        db.update("INSERT INTO after_sale (id,order_id,service_type,reason,evidence_urls,review_status,created_at) "
                + "VALUES (701,502,1,'破损','[\"/api/v1/files/1\"]',0,CURRENT_TIMESTAMP)");
        JsonNode orders = success(get("/admin/orders?status=5", admin));
        assertEquals(1, orders.get("total").asInt());
        assertEquals("ORDER-B", orders.get("records").get(0).get("orderNo").asString());
        assertEquals("ORDER-A", success(get("/admin/orders/501", admin)).get("orderNo").asString());
        assertEquals(2, success(post("/admin/orders/501/ship", "{\"logisticsNo\":\"SF001\"}", admin))
                .get("status").asInt());
        assertEquals(0, success(get("/admin/orders/501/after-sales", admin)).size());
        assertEquals(1, success(get("/admin/orders/502/after-sales", admin)).size());
        assertEquals(1, success(put("/admin/after-sales/701/review", "{\"reviewStatus\":1}", admin))
                .get("reviewStatus").asInt());
        assertEquals(200, post("/admin/after-sales/701/resolve", "{}", admin).statusCode());
        assertEquals("200.00", success(get("/admin/orders/502", admin)).get("refundedAmount").asString());
        db.update("INSERT INTO after_sale (id,order_id,service_type,reason,evidence_urls,review_status,created_at) "
                + "VALUES (702,502,2,'换货','[\"/api/v1/files/2\"]',0,CURRENT_TIMESTAMP)");
        assertEquals(1, success(put("/admin/after-sales/702/review", "{\"reviewStatus\":1}", admin))
                .get("reviewStatus").asInt());
        assertEquals("SF002", success(post("/admin/after-sales/702/resolve",
                "{\"exchangeLogisticsNo\":\"SF002\"}", admin)).get("exchangeLogisticsNo").asString());

        assertEquals(1, success(get("/admin/reviews?orderNo=ORDER-B&rating=5", admin)).get("total").asInt());
        assertEquals("ORDER-B", success(get("/admin/reviews/901", admin)).get("orderNo").asString());
        assertEquals(200, delete("/admin/reviews/901", admin).statusCode());
        assertEquals(0, success(get("/admin/reviews?orderNo=ORDER-B", admin)).get("total").asInt());

        String today = LocalDate.now(ZoneId.of("Asia/Shanghai")).toString();
        JsonNode dashboard = success(get("/admin/dashboard?from=" + today + "&to=" + today, admin));
        assertEquals(2, dashboard.get("orderCount").asInt());
        assertEquals("200.00", dashboard.get("refundedAmount").asString());
        assertEquals(1, dashboard.get("trend").size());
    }

    private void insertOrder(long id, String no, long buyer, long merchant, int status, String total,
                             int refunded, LocalDateTime paidAt, LocalDateTime completedAt) {
        db.update("INSERT INTO shop_order (id,order_no,buyer_id,merchant_id,status,total_amount,paid_amount,"
                        + "refunded_amount,recipient,recipient_phone,recipient_address,paid_at,completed_at,"
                        + "created_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                id, no, buyer, merchant, status, new java.math.BigDecimal(total),
                new java.math.BigDecimal(total), new java.math.BigDecimal(refunded),
                "读者", "13800000003", "上海市测试路 1 号", paidAt, completedAt, paidAt);
    }

    private String token(long userId, SessionArea area) {
        return sessions.issue(userId, area, false).token();
    }

    private JsonNode success(HttpResponse<String> response) {
        assertEquals(200, response.statusCode(), response.body());
        JsonNode root = json.readTree(response.body());
        assertEquals(1, root.get("code").asInt(), response.body());
        return root.get("data");
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return http.send(request(path, token).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> delete(String path, String token) throws Exception {
        return http.send(request(path, token).DELETE().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String body, String token) throws Exception {
        HttpRequest.Builder builder = request(path, token);
        if (body != null) {
            builder.header("Content-Type", "application/json");
        }
        return http.send(builder.POST(body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> put(String path, String body, String token) throws Exception {
        return http.send(request(path, token).header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path, String token) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(
                URI.create("http://127.0.0.1:" + port + "/api/v1" + path));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }
}
