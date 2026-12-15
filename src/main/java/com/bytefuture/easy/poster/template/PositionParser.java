package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Position;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Locale;

/**
 * 模板定位解析器
 *
 * @author biaoy
 * @since 0.3.0
 */
public final class PositionParser {

    private PositionParser() {
    }

    /**
     * 解析定位配置
     *
     * @param node 定位节点，支持字符串或对象
     * @param path 模板字段路径
     * @return 定位配置，入参为空时返回 null
     */
    public static Position parse(JsonNode node, String path) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isTextual()) {
            return RelativePosition.of(parseDirection(node.textValue(), path), Margin.of(0));
        }
        if (!node.isObject()) {
            throw new TemplateException(path, "position must be a string or object");
        }

        String mode = optionalText(node, "mode", path);
        if (mode == null) {
            throw new TemplateException(path, "position mode is required");
        }
        String normalizedMode = mode.trim().toLowerCase(Locale.ROOT);
        if ("absolute".equals(normalizedMode)) {
            return parseAbsolute(node, path);
        }
        if ("relative".equals(normalizedMode)) {
            return parseRelative(node, path);
        }
        throw new TemplateException(path, "unsupported position mode: " + mode);
    }

    /**
     * 解析参考方向，忽略大小写与下划线
     *
     * @param value 方向名称
     * @param path  模板字段路径
     * @return 参考方向
     */
    public static Direction parseDirection(String value, String path) {
        if (value == null || value.trim().isEmpty()) {
            throw new TemplateException(path, "position anchor can not be empty");
        }
        String normalized = normalize(value);
        for (Direction direction : Direction.values()) {
            if (normalize(direction.name()).equals(normalized)) {
                return direction;
            }
        }
        throw new TemplateException(path, "unsupported position anchor: " + value);
    }

    private static Position parseAbsolute(JsonNode node, String path) {
        int x = requiredInt(node, "x", path);
        int y = requiredInt(node, "y", path);
        String anchor = optionalText(node, "anchor", path);
        Direction direction = anchor == null ? Direction.TOP_LEFT : parseDirection(anchor, path + ".anchor");
        return AbsolutePosition.of(Point.of(x, y), direction);
    }

    private static Position parseRelative(JsonNode node, String path) {
        String anchor = optionalText(node, "anchor", path);
        if (anchor == null) {
            throw new TemplateException(path, "relative position anchor is required");
        }
        Direction direction = parseDirection(anchor, path + ".anchor");
        return RelativePosition.of(direction, parseMargin(node.get("margin"), path + ".margin"));
    }

    /**
     * 解析边距，支持数字、对象与数组
     *
     * @param node 边距节点
     * @param path 模板字段路径
     * @return 边距
     */
    public static Margin parseMargin(JsonNode node, String path) {
        if (node == null || node.isNull()) {
            return Margin.of(0);
        }
        if (node.isNumber()) {
            return Margin.of(node.intValue());
        }
        if (node.isArray()) {
            if (node.size() != 4) {
                throw new TemplateException(path, "margin array must contain 4 numbers");
            }
            return Margin.of(requiredInt(node.get(0), path + "[0]"), requiredInt(node.get(1), path + "[1]"),
                    requiredInt(node.get(2), path + "[2]"), requiredInt(node.get(3), path + "[3]"));
        }
        if (node.isObject()) {
            return Margin.of(optionalInt(node, "left", path), optionalInt(node, "top", path),
                    optionalInt(node, "right", path), optionalInt(node, "bottom", path));
        }
        throw new TemplateException(path, "margin must be a number, object or array");
    }

    private static int requiredInt(JsonNode node, String field, String path) {
        JsonNode value = node.get(field);
        if (value == null || !value.isNumber()) {
            throw new TemplateException(path + "." + field, "field is required and must be a number");
        }
        return value.intValue();
    }

    private static int requiredInt(JsonNode node, String path) {
        if (node == null || !node.isNumber()) {
            throw new TemplateException(path, "value must be a number");
        }
        return node.intValue();
    }

    private static int optionalInt(JsonNode node, String field, String path) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return 0;
        }
        if (!value.isNumber()) {
            throw new TemplateException(path + "." + field, "value must be a number");
        }
        return value.intValue();
    }

    private static String optionalText(JsonNode node, String field, String path) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isTextual()) {
            throw new TemplateException(path + "." + field, "value must be a string");
        }
        return value.textValue();
    }

    private static String normalize(String value) {
        return value.trim().replace("_", "").toUpperCase(Locale.ROOT);
    }
}
