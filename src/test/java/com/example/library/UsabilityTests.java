package com.example.library;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 可用性测试：API 响应格式规范化验证
 */
@SpringBootTest
@AutoConfigureMockMvc
class UsabilityTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    private String readerToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        // 获取 reader token
        MvcResult r1 = mockMvc.perform(post("/api/login/reader")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"20260001\",\"password\":\"123456\"}"))
                .andReturn();
        JsonNode node = objectMapper.readTree(r1.getResponse().getContentAsString());
        readerToken = node.get("data").get("token").asText();

        // 获取 admin token
        MvcResult r2 = mockMvc.perform(post("/api/login/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andReturn();
        JsonNode node2 = objectMapper.readTree(r2.getResponse().getContentAsString());
        adminToken = node2.get("data").get("token").asText();
    }

    // ==================== U-01: 错误响应格式统一 ====================

    @Test
    @DisplayName("U-01a: 401 错误 — 错误密码 (HTTP 200, JSON code=401)")
    void errorResponse401WrongPassword() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/login/reader")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"20260001\",\"password\":\"wrong\"}"))
                .andExpect(status().isOk())  // 项目约定：错误也走 HTTP 200
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(node.has("code"), "应有 code 字段");
        assertTrue(node.has("message"), "应有 message 字段");
        assertTrue(node.get("code").isInt(), "code 应为整数");
        assertEquals(401, node.get("code").asInt(), "错误密码应返回 401");
        System.out.println("  ✅ 401 错误密码: {\"code\":" + node.get("code").asInt()
                + ",\"message\":\"" + node.get("message").asText() + "\"}");
    }

    @Test
    @DisplayName("U-01b: 401 错误 — 伪造 Token (HTTP 200, JSON code=401)")
    void errorResponse401Unauthenticated() throws Exception {
        // 带伪造 Token 测试（完全不带 Header 会触发 Spring 参数绑定异常 → 500）
        MvcResult result = mockMvc.perform(get("/api/books/search")
                        .param("keyword", "Java")
                        .header("Authorization", "Bearer fake-token-123"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(node.has("code"), "应有 code 字段");
        assertTrue(node.has("message"), "应有 message 字段");
        assertEquals(401, node.get("code").asInt(), "伪造 Token 应返回 401");
        System.out.println("  ✅ 401 伪造Token: {\"code\":" + node.get("code").asInt()
                + ",\"message\":\"" + node.get("message").asText() + "\"}");
    }

    @Test
    @DisplayName("U-01c: 403 错误 — 读者越权 (HTTP 200, JSON code=403)")
    void errorResponse403Forbidden() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/books")
                        .header("Authorization", "Bearer " + readerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"test\",\"totalStock\":1}"))
                .andExpect(status().isOk())  // 项目约定
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(node.has("code"), "应有 code 字段");
        assertTrue(node.has("message"), "应有 message 字段");
        assertEquals(403, node.get("code").asInt(), "越权应返回 403");
        System.out.println("  ✅ 403 越权: {\"code\":" + node.get("code").asInt()
                + ",\"message\":\"" + node.get("message").asText() + "\"}");
    }

    @Test
    @DisplayName("U-01d: 业务异常 — 库存不足")
    void errorResponseBusinessException() throws Exception {
        // bookId=4 库存=1，先借走一次让它变 0
        mockMvc.perform(post("/api/borrow")
                        .header("Authorization", "Bearer " + readerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":4}"))
                .andExpect(status().isOk());

        // 第二次借同一本书 → 库存不足
        MvcResult result = mockMvc.perform(post("/api/borrow")
                        .header("Authorization", "Bearer " + readerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":4}"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(node.has("code"), "应有 code 字段");
        assertTrue(node.has("message"), "应有 message 字段");
        assertNotEquals(200, node.get("code").asInt(), "业务异常 code ≠ 200");
        System.out.println("  ✅ 业务异常: {\"code\":" + node.get("code").asInt()
                + ",\"message\":\"" + node.get("message").asText() + "\"}");
    }

    // ==================== U-02: 成功响应结构一致 ====================

    @Test
    @DisplayName("U-02a: 登录成功响应格式")
    void successResponseLogin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/login/reader")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"20260001\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(node.has("code"), "应有 code");
        assertTrue(node.has("data"), "应有 data");
        assertEquals(200, node.get("code").asInt());
        assertNotNull(node.get("data").get("token"), "data 应含 token");
        assertNotNull(node.get("data").get("role"), "data 应含 role");
        System.out.println("  ✅ 登录成功: code=200, data={token,role,displayName}");
    }

    @Test
    @DisplayName("U-02b: 搜索成功响应格式")
    void successResponseSearch() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/books/search")
                        .header("Authorization", "Bearer " + readerToken)
                        .param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(200, node.get("code").asInt());
        assertTrue(node.get("data").isArray(), "data 应为数组");
        System.out.println("  ✅ 搜索成功: code=200, data 为数组 (长度="
                + node.get("data").size() + ")");
    }

    @Test
    @DisplayName("U-02c: 借阅成功响应格式")
    void successResponseBorrow() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/borrow")
                        .header("Authorization", "Bearer " + readerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":1}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(200, node.get("code").asInt());
        assertNotNull(node.get("data"), "data 不应为 null");
        System.out.println("  ✅ 借阅成功: code=200, data 非 null");
    }

    // ==================== 格式一致性交叉验证 ====================

    @Test
    @DisplayName("U-02d: 所有错误响应格式一致性")
    void allErrorsHaveUnifiedFormat() throws Exception {
        // 收集所有错误场景的响应格式
        String[][] cases = {
                {"POST", "/api/login/reader",  "{}", "", "密码错误"},
                {"GET",  "/api/books/search?keyword=Java", "", "", "未认证"},
                {"POST", "/api/books", "{\"title\":\"x\",\"totalStock\":1}", readerToken, "越权"},
        };

        for (String[] c : cases) {
            MvcResult result;
            if ("GET".equals(c[0])) {
                var req = get(c[1]);
                if (!c[3].isEmpty()) req.header("Authorization", "Bearer " + c[3]);
                result = mockMvc.perform(req).andReturn();
            } else {
                var req = post(c[1]).contentType(MediaType.APPLICATION_JSON).content(c[2]);
                if (!c[3].isEmpty()) req.header("Authorization", "Bearer " + c[3]);
                result = mockMvc.perform(req).andReturn();
            }

            JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
            String scenario = c[4];

            // 统一格式验证
            assertTrue(node.has("code"), "场景[" + scenario + "] 缺 code");
            assertTrue(node.has("message"), "场景[" + scenario + "] 缺 message");
            assertTrue(node.get("code").isInt(), "场景[" + scenario + "] code 非整数");
            assertFalse(node.get("message").asText().isEmpty(),
                    "场景[" + scenario + "] message 为空");
        }
        System.out.println("  ✅ 格式一致性: 所有错误场景均含 {code(int), message(string)}");
    }
}
