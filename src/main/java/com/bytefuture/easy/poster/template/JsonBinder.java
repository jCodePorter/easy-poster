package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BigIntegerNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.DecimalNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.LongNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JSON 数据绑定器，递归替换模板中的 ${key} 占位符
 *
 * @author biaoy
 * @since 0.3.0
 */
public class JsonBinder {

    /**
     * 占位符语法
     */
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^{}]+)}");

    /**
     * 转义标记，用于保护 $${ 字面量
     */
    private static final String ESCAPE_MARKER = "\u0000";

    /**
     * 使用严格缺失值策略绑定数据
     *
     * @param root 模板 JSON
     * @param data 数据源
     * @return 绑定后的 JSON
     */
    public JsonNode bind(JsonNode root, Map<String, Object> data) {
        return bind(root, data, MissingValuePolicy.STRICT);
    }

    /**
     * 绑定数据到模板 JSON
     *
     * @param root   模板 JSON
     * @param data   数据源，可为 null
     * @param policy 缺失值处理策略
     * @return 绑定后的 JSON
     */
    public JsonNode bind(JsonNode root, Map<String, Object> data, MissingValuePolicy policy) {
        if (root == null) {
            throw new TemplateException("template", "template json can not be null");
        }
        MissingValuePolicy actualPolicy = policy == null ? MissingValuePolicy.STRICT : policy;
        return bindNode(root, data == null ? null : data, actualPolicy, "");
    }

    private JsonNode bindNode(JsonNode node, Map<?, ?> data, MissingValuePolicy policy, String path) {
        if (node == null || node.isNull()) {
            return node;
        }
        if (node.isTextual()) {
            return resolveText(node.textValue(), data, policy, path);
        }
        if (node.isObject()) {
            ObjectNode result = JsonNodeFactory.instance.objectNode();
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                result.set(field.getKey(), bindNode(field.getValue(), data, policy, childPath(path, field.getKey())));
            }
            return result;
        }
        if (node.isArray()) {
            ArrayNode result = JsonNodeFactory.instance.arrayNode();
            for (int i = 0; i < node.size(); i++) {
                result.add(bindNode(node.get(i), data, policy, path + "[" + i + "]"));
            }
            return result;
        }
        return node;
    }

    private JsonNode resolveText(String text, Map<?, ?> data, MissingValuePolicy policy, String path) {
        String escaped = text.replace("$${", ESCAPE_MARKER);
        Matcher wholeMatcher = PLACEHOLDER.matcher(escaped);
        if (wholeMatcher.matches()) {
            Lookup lookup = lookup(wholeMatcher.group(1), data);
            if (!lookup.found) {
                return missingValue(wholeMatcher.group(1), policy, path);
            }
            return toJsonNode(lookup.value);
        }

        Matcher matcher = PLACEHOLDER.matcher(escaped);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            Lookup lookup = lookup(matcher.group(1), data);
            String replacement;
            if (lookup.found) {
                replacement = lookup.value == null ? "" : String.valueOf(lookup.value);
            } else {
                replacement = missingValue(matcher.group(1), policy, path).asText();
            }
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(buffer);
        return TextNode.valueOf(buffer.toString().replace(ESCAPE_MARKER, "${"));
    }

    private JsonNode missingValue(String key, MissingValuePolicy policy, String path) {
        if (policy == MissingValuePolicy.EMPTY) {
            return TextNode.valueOf("");
        }
        throw new TemplateException(path, "missing value for key: " + key);
    }

    private JsonNode toJsonNode(Object value) {
        if (value == null) {
            return NullNode.instance;
        }
        if (value instanceof Boolean) {
            return BooleanNode.valueOf((Boolean) value);
        }
        if (value instanceof BigInteger) {
            return BigIntegerNode.valueOf((BigInteger) value);
        }
        if (value instanceof BigDecimal) {
            return DecimalNode.valueOf((BigDecimal) value);
        }
        if (value instanceof Integer || value instanceof Long || value instanceof Short || value instanceof Byte) {
            return LongNode.valueOf(((Number) value).longValue());
        }
        if (value instanceof Number) {
            return DoubleNode.valueOf(((Number) value).doubleValue());
        }
        return TextNode.valueOf(String.valueOf(value));
    }

    private Lookup lookup(String key, Map<?, ?> data) {
        if (data == null || key == null || key.isEmpty()) {
            return Lookup.missing();
        }
        Object current = data;
        for (String segment : key.split("\\.")) {
            if (!(current instanceof Map)) {
                return Lookup.missing();
            }
            Map<?, ?> currentMap = (Map<?, ?>) current;
            if (!currentMap.containsKey(segment)) {
                return Lookup.missing();
            }
            current = currentMap.get(segment);
        }
        return Lookup.found(current);
    }

    private String childPath(String path, String field) {
        if (path == null || path.isEmpty()) {
            return field;
        }
        return path + "." + field;
    }

    /**
     * 键查找结果
     */
    private static final class Lookup {

        private final boolean found;

        private final Object value;

        private Lookup(boolean found, Object value) {
            this.found = found;
            this.value = value;
        }

        private static Lookup found(Object value) {
            return new Lookup(true, value);
        }

        private static Lookup missing() {
            return new Lookup(false, null);
        }
    }
}
