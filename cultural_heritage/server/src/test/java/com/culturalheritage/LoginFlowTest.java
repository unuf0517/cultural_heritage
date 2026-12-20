package com.culturalheritage;

import com.culturalheritage.auth.LoginChallenges;
import com.culturalheritage.service.LoginMailer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:login_flow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LoginFlowTest {
    @Autowired JdbcTemplate db;
    @Autowired LoginChallenges challenges;
    @MockitoBean LoginMailer mailer;
    @LocalServerPort int port;
    final HttpClient http = HttpClient.newHttpClient();
    final JsonMapper json = JsonMapper.builder().build();

    @DynamicPropertySource
    static void signingKey(DynamicPropertyRegistry registry) {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String encoded = Base64.getEncoder().encodeToString(key);
        registry.add("heritage.auth.jwt-secret", () -> encoded);
    }

    @BeforeAll
    void fixtures() {
        db.execute("""
                CREATE TABLE sys_role (id BIGINT PRIMARY KEY, account_type INT, status INT)
                """);
        db.execute("""
                CREATE TABLE sys_user (id BIGINT PRIMARY KEY, role_id BIGINT NOT NULL, username VARCHAR(50),
                  password_hash VARCHAR(255), nickname VARCHAR(50), real_name VARCHAR(50),
                  avatar_url VARCHAR(512), email VARCHAR(128), phone VARCHAR(20), gender INT DEFAULT 0,
                  status INT DEFAULT 1, is_deleted INT DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)
                """);
        db.execute("""
                CREATE TABLE sys_menu (id BIGINT PRIMARY KEY, parent_id BIGINT, menu_code VARCHAR(64),
                  name VARCHAR(50), menu_type INT, route_path VARCHAR(200), permission_code VARCHAR(100),
                  sort_order INT, status INT)
                """);
        db.execute("CREATE TABLE sys_role_menu (role_id BIGINT, menu_id BIGINT)");
        db.update("INSERT INTO sys_role VALUES (101, 1, 1), (102, 2, 1), (103, 3, 1)");
        String hash = new BCryptPasswordEncoder(4).encode("test-password");
        db.update("INSERT INTO sys_user (id,role_id,username,email,password_hash) VALUES (?,?,?, ?, ?)",
                21, 102, "reader", "reader@example.com", hash);
        db.update("INSERT INTO sys_user (id,role_id,username,email,password_hash) VALUES (?,?,?, ?, ?)",
                22, 101, "testadmin", "admin@example.com", hash);
        db.update("INSERT INTO sys_menu VALUES (71,NULL,'products','商品管理',2,'/products','product:manage',0,1)");
        db.update("INSERT INTO sys_role_menu VALUES (103,71)");
    }

    @Test
    void userKeepsSessionOnApprovalAndLosesMerchantAccessWhenRoleChanges() throws Exception {
        String sendBody = """
                {"email":"reader@example.com","purpose":"login"}
                """;
        assertEquals(200, post("/auth/codes", sendBody, null).statusCode());
        var delivered = ArgumentCaptor.forClass(String.class);
        verify(mailer).send(eq("reader@example.com"), delivered.capture());
        String payload = """
                {"email":"reader@example.com","code":"%s"}
                """.formatted(delivered.getValue());
        var login = post("/auth/login", payload, null);
        assertEquals(200, login.statusCode());
        String token = data(login).get("token").asString();
        assertEquals(2, data(login).get("user").get("accountType").asInt());
        assertFalse(data(login).get("user").has("passwordHash"));
        assertEquals(401, post("/auth/login", payload, null).statusCode());
        assertEquals(403, get("/admin/profile", token).statusCode());
        assertEquals(403, get("/merchant/menus/me", token).statusCode());
        assertEquals(401, get("/app/profile", invalidSignature(token)).statusCode());

        db.update("UPDATE sys_user SET role_id=103 WHERE id=21");
        assertEquals(3, data(get("/app/profile", token)).get("accountType").asInt());
        assertEquals("products", data(get("/merchant/menus/me", token)).get(0).get("menuCode").asString());
        db.update("UPDATE sys_user SET role_id=102 WHERE id=21");
        assertEquals(403, get("/merchant/menus/me", token).statusCode());

        assertEquals(200, post("/auth/logout", null, token).statusCode());
        assertEquals(401, get("/app/profile", token).statusCode());
    }

    @Test
    void adminLoginAndUserLoginKeepSeparateAreas() throws Exception {
        assertTrue(data(get("/auth/captcha", null)).get("image").asString().startsWith("data:image/png;base64,"));
        challenges.put("captcha:admin-check", "AB234", 60, 1);
        var login = post("/admin/auth/login", """
                {"username":"testadmin","password":"test-password","captchaId":"admin-check","captchaCode":"ab234"}
                """, null);
        assertEquals(200, login.statusCode());
        String token = data(login).get("token").asString();
        assertEquals(1, data(get("/admin/profile", token)).get("accountType").asInt());
        assertEquals(403, get("/app/profile", token).statusCode());
        assertEquals(403, get("/merchant/menus/me", token).statusCode());

        challenges.put("captcha:reader-check", "AB234", 60, 1);
        assertEquals(401, post("/admin/auth/login", """
                {"username":"reader","password":"test-password","captchaId":"reader-check","captchaCode":"AB234"}
                """, null).statusCode());
        challenges.put("email:admin@example.com", "123456", 60, 1);
        assertEquals(401, post("/auth/login", """
                {"email":"admin@example.com","code":"123456"}
                """, null).statusCode());
    }

    private JsonNode data(HttpResponse<String> response) {
        assertEquals(200, response.statusCode(), response.body());
        var result = json.readTree(response.body());
        assertEquals(1, result.get("code").asInt());
        return result.get("data");
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return http.send(request(path, token).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String body, String token) throws Exception {
        var builder = request(path, token);
        var publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body);
        if (body != null) builder.header("Content-Type", "application/json");
        return http.send(builder.POST(publisher).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path, String token) {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/v1" + path));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return builder;
    }

    private static String invalidSignature(String token) {
        int index = token.lastIndexOf('.') + 1;
        return token.substring(0, index) + (token.charAt(index) == 'A' ? "B" : "A") + token.substring(index + 1);
    }
}
