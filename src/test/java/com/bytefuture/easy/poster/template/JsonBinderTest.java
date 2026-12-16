package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 数据绑定功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class JsonBinderTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final JsonBinder binder = new JsonBinder();

    @Test
    public void testWholePlaceholderKeepsNumber() throws Exception {
        JsonNode result = binder.bind(json("{\"width\":\"${w}\"}"), data("w", 750));

        assertTrue(result.get("width").isNumber());
        assertEquals(750, result.get("width").intValue());
    }

    @Test
    public void testWholePlaceholderKeepsBoolean() throws Exception {
        JsonNode result = binder.bind(json("{\"visible\":\"${flag}\"}"), data("flag", true));

        assertTrue(result.get("visible").isBoolean());
        assertTrue(result.get("visible").booleanValue());
    }

    @Test
    public void testPartialPlaceholderConcatenates() throws Exception {
        JsonNode result = binder.bind(json("{\"text\":\"欢迎 ${name}\"}"), data("name", "小明"));

        assertEquals("欢迎 小明", result.get("text").textValue());
    }

    @Test
    public void testNestedKeyTraversal() throws Exception {
        Map<String, Object> user = new HashMap<>();
        user.put("name", "小明");
        JsonNode result = binder.bind(json("{\"text\":\"${user.name}\"}"), data("user", user));

        assertEquals("小明", result.get("text").textValue());
    }

    @Test
    public void testMissingValueStrict() throws Exception {
        try {
            binder.bind(json("{\"elements\":[{\"text\":\"${name}\"}]}"), new HashMap<>());
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals("elements[0].text", e.getPath());
            assertTrue(e.getMessage().contains("${name}") || e.getMessage().contains("name"));
        }
    }

    @Test
    public void testMissingValueEmpty() throws Exception {
        JsonNode result = binder.bind(json("{\"text\":\"你好 ${name}\"}"), new HashMap<>(),
                MissingValuePolicy.EMPTY);

        assertEquals("你好 ", result.get("text").textValue());
    }

    @Test
    public void testEscapePlaceholder() throws Exception {
        JsonNode result = binder.bind(json("{\"text\":\"$${name}\"}"), new HashMap<>());

        assertEquals("${name}", result.get("text").textValue());
    }

    @Test
    public void testNullValue() throws Exception {
        Map<String, Object> data = new HashMap<>();
        data.put("name", null);

        JsonNode whole = binder.bind(json("{\"text\":\"${name}\"}"), data);
        assertTrue(whole.get("text").isNull());

        JsonNode partial = binder.bind(json("{\"text\":\"hi ${name}\"}"), data);
        assertEquals("hi ", partial.get("text").textValue());
    }

    @Test
    public void testArrayPathInError() throws Exception {
        try {
            binder.bind(json("{\"elements\":[{\"type\":\"text\"},{\"text\":\"${missing}\"}]}"), new HashMap<>());
            fail("expected TemplateException");
        } catch (TemplateException e) {
            assertEquals("elements[1].text", e.getPath());
        }
    }

    @Test
    public void testPartialPlaceholderWithNumber() throws Exception {
        JsonNode result = binder.bind(json("{\"text\":\"数 ${n}\"}"), data("n", 42));

        assertEquals("数 42", result.get("text").textValue());
    }

    private JsonNode json(String json) throws Exception {
        return objectMapper.readTree(json);
    }

    private Map<String, Object> data(String key, Object value) {
        Map<String, Object> data = new HashMap<>();
        data.put(key, value);
        return data;
    }
}
