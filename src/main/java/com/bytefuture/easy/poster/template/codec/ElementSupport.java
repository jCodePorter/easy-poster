package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.GradientDirection;
import com.bytefuture.easy.poster.model.GradientType;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;
import com.bytefuture.easy.poster.template.GradientNode;
import com.bytefuture.easy.poster.template.PositionParser;
import com.bytefuture.easy.poster.template.ShadowNode;
import com.bytefuture.easy.poster.utils.ImageUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 元素解码支持方法
 *
 * @author biaoy
 * @since 0.3.0
 */
public final class ElementSupport {

    /**
     * 嵌套元素转换使用的 JSON 映射器
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 通用元素字段
     */
    private static final Set<String> COMMON_KEYS = new HashSet<>(Arrays.asList(
            "type", "id", "zIndex", "position", "alpha", "rotate", "color", "gradient", "shadow"));

    private ElementSupport() {
    }

    /**
     * 严格模式下校验元素字段是否未知
     *
     * @param node    元素节点
     * @param context 解码上下文
     * @param keys    元素专属字段
     */
    public static void checkKeys(ElementNode node, DecodeContext context, String... keys) {
        if (!context.getRenderOptions().isStrictKeys()) {
            return;
        }
        Set<String> allowed = new HashSet<>(COMMON_KEYS);
        allowed.addAll(Arrays.asList(keys));
        for (String key : node.getProperties().keySet()) {
            if (!allowed.contains(key)) {
                throw new TemplateException(context.getPath() + "." + key,
                        "unknown field for element type: " + node.getType());
            }
        }
    }

    /**
     * 严格模式下校验对象字段是否未知
     *
     * @param map     对象字段
     * @param path    字段路径
     * @param context 解码上下文
     * @param keys    允许的字段
     */
    public static void checkMapKeys(Map<String, Object> map, String path, DecodeContext context, String... keys) {
        if (!context.getRenderOptions().isStrictKeys()) {
            return;
        }
        Set<String> allowed = new HashSet<>(Arrays.asList(keys));
        for (String key : map.keySet()) {
            if (!allowed.contains(key)) {
                throw new TemplateException(path + "." + key, "unknown field");
            }
        }
    }

    /**
     * 读取必填字符串
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 字符串值
     */
    public static String requiredString(ElementNode node, String key, String path) {
        String value = optionalString(node, key, path);
        if (value == null) {
            throw new TemplateException(path + "." + key, "field is required");
        }
        return value;
    }

    /**
     * 读取非空字符串
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 字符串值，不存在时返回 null
     */
    public static String optionalString(ElementNode node, String key, String path) {
        return toStringValue(node.getProperties().get(key), path + "." + key);
    }

    /**
     * 读取必填整数
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 整数值
     */
    public static int requiredInt(ElementNode node, String key, String path) {
        Integer value = optionalInt(node, key, path);
        if (value == null) {
            throw new TemplateException(path + "." + key, "field is required");
        }
        return value;
    }

    /**
     * 读取整数
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 整数值，不存在时返回 null
     */
    public static Integer optionalInt(ElementNode node, String key, String path) {
        Object value = node.getProperties().get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).intValue();
    }

    /**
     * 读取浮点数
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 浮点值，不存在时返回 null
     */
    public static Double optionalDouble(ElementNode node, String key, String path) {
        Object value = node.getProperties().get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).doubleValue();
    }

    /**
     * 读取布尔值，不存在时返回默认值
     *
     * @param node         元素节点
     * @param key          字段名
     * @param path         元素路径
     * @param defaultValue 默认值
     * @return 布尔值
     */
    public static boolean optionalBoolean(ElementNode node, String key, String path, boolean defaultValue) {
        Boolean value = optionalBoolean(node, key, path);
        return value == null ? defaultValue : value;
    }

    /**
     * 读取布尔值
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 布尔值，不存在时返回 null
     */
    public static Boolean optionalBoolean(ElementNode node, String key, String path) {
        Object value = node.getProperties().get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Boolean)) {
            throw new TemplateException(path + "." + key, "field must be a boolean");
        }
        return (Boolean) value;
    }

    /**
     * 读取必填对象
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 对象字段
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> requiredMap(ElementNode node, String key, String path) {
        Map<String, Object> value = optionalMap(node, key, path);
        if (value == null) {
            throw new TemplateException(path + "." + key, "field is required");
        }
        return value;
    }

    /**
     * 读取对象
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 对象字段，不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> optionalMap(ElementNode node, String key, String path) {
        Object value = node.getProperties().get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Map)) {
            throw new TemplateException(path + "." + key, "field must be an object");
        }
        return (Map<String, Object>) value;
    }

    /**
     * 读取数组
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 数组字段，不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    public static List<Object> optionalList(ElementNode node, String key, String path) {
        Object value = node.getProperties().get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof List)) {
            throw new TemplateException(path + "." + key, "field must be an array");
        }
        return (List<Object>) value;
    }

    /**
     * 读取枚举
     *
     * @param type 枚举类型
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @param <E>  枚举类型
     * @return 枚举值，不存在时返回 null
     */
    public static <E extends Enum<E>> E optionalEnum(Class<E> type, ElementNode node, String key, String path) {
        String value = optionalString(node, key, path);
        return value == null ? null : parseEnum(type, value, path + "." + key);
    }

    /**
     * 解析枚举，忽略大小写与下划线
     *
     * @param type  枚举类型
     * @param value 枚举名称
     * @param path  字段路径
     * @param <E>   枚举类型
     * @return 枚举值
     */
    public static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String path) {
        if (value == null || value.trim().isEmpty()) {
            throw new TemplateException(path, "value can not be empty");
        }
        String normalized = normalizeEnum(value);
        for (E constant : type.getEnumConstants()) {
            if (normalizeEnum(constant.name()).equals(normalized)) {
                return constant;
            }
        }
        throw new TemplateException(path, "unsupported value: " + value);
    }

    /**
     * 构建渐变
     *
     * @param node 渐变节点
     * @param path 字段路径
     * @return 渐变
     */
    public static Gradient buildGradient(GradientNode node, String path) {
        if (node == null) {
            return null;
        }
        return buildGradient(node.getColors(), node.getDirection(), node.getType(), node.getFractions(), path);
    }

    /**
     * 构建渐变
     *
     * @param colors     颜色字符串
     * @param direction  渐变方向
     * @param type       渐变类型
     * @param fractions  渐变色位置
     * @param path       字段路径
     * @return 渐变
     */
    public static Gradient buildGradient(String[] colors, String direction, String type,
                                         float[] fractions, String path) {
        if (colors == null || colors.length < 2) {
            throw new TemplateException(path + ".colors", "gradient requires at least 2 colors");
        }
        Color[] colorArray = new Color[colors.length];
        for (int i = 0; i < colors.length; i++) {
            colorArray[i] = ColorParser.parse(colors[i], path + ".colors[" + i + "]");
        }
        if (direction == null || direction.trim().isEmpty()) {
            throw new TemplateException(path + ".direction", "gradient direction is required");
        }
        GradientDirection gradientDirection = parseEnum(GradientDirection.class, direction, path + ".direction");
        Gradient gradient = Gradient.of(colorArray, gradientDirection);
        if (type != null) {
            GradientType gradientType = parseEnum(GradientType.class, type, path + ".type");
            if (gradientType == GradientType.RADIAL) {
                gradient.radial();
            }
        }
        if (fractions != null) {
            if (fractions.length != colors.length) {
                throw new TemplateException(path + ".fractions", "fractions length must equal colors length");
            }
            gradient.setFractions(fractions);
        }
        return gradient;
    }

    /**
     * 从对象字段构建渐变
     *
     * @param map  渐变字段
     * @param path 字段路径
     * @return 渐变
     */
    public static Gradient buildGradient(Map<String, Object> map, String path) {
        if (map == null) {
            return null;
        }
        String[] colors = toStringArray(map.get("colors"), path + ".colors");
        String direction = toStringValue(map.get("direction"), path + ".direction");
        String type = toStringValue(map.get("type"), path + ".type");
        float[] fractions = toFloatArray(map.get("fractions"), path + ".fractions");
        return buildGradient(colors, direction, type, fractions, path);
    }

    /**
     * 构建阴影
     *
     * @param node 阴影节点
     * @param path 字段路径
     * @return 阴影
     */
    public static Shadow buildShadow(ShadowNode node, String path) {
        if (node == null) {
            return null;
        }
        if (node.getColor() == null || node.getColor().trim().isEmpty()) {
            throw new TemplateException(path + ".color", "shadow color is required");
        }
        int offsetX = node.getOffsetX() == null ? 0 : node.getOffsetX();
        int offsetY = node.getOffsetY() == null ? 0 : node.getOffsetY();
        int blurRadius = node.getBlurRadius() == null ? 0 : node.getBlurRadius();
        return Shadow.of(ColorParser.parse(node.getColor(), path + ".color"), offsetX, offsetY, blurRadius);
    }

    /**
     * 将字符串数组字段转换为数组
     *
     * @param value 字段值
     * @param path  字段路径
     * @return 字符串数组
     */
    public static String[] toStringArray(Object value, String path) {
        if (value == null) {
            return null;
        }
        if (!(value instanceof List)) {
            throw new TemplateException(path, "field must be an array");
        }
        List<?> list = (List<?>) value;
        String[] result = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (!(item instanceof String)) {
                throw new TemplateException(path + "[" + i + "]", "array item must be a string");
            }
            result[i] = (String) item;
        }
        return result;
    }

    /**
     * 将数字数组字段转换为 float 数组
     *
     * @param value 字段值
     * @param path  字段路径
     * @return float 数组
     */
    public static float[] toFloatArray(Object value, String path) {
        if (value == null) {
            return null;
        }
        if (!(value instanceof List)) {
            throw new TemplateException(path, "field must be an array");
        }
        List<?> list = (List<?>) value;
        float[] result = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (!(item instanceof Number)) {
                throw new TemplateException(path + "[" + i + "]", "array item must be a number");
            }
            result[i] = ((Number) item).floatValue();
        }
        return result;
    }

    /**
     * 将字段值转换为字符串
     *
     * @param value 字段值
     * @param path  字段路径
     * @return 字符串
     */
    public static String toStringValue(Object value, String path) {
        if (value == null) {
            return null;
        }
        if (!(value instanceof String)) {
            throw new TemplateException(path, "field must be a string");
        }
        return (String) value;
    }

    /**
     * 应用通用元素字段
     *
     * @param element 元素
     * @param node    元素节点
     * @param context 解码上下文
     */
    public static void applyCommon(AbstractElement<?> element, ElementNode node, DecodeContext context) {
        String path = context.getPath();
        if (node.getId() != null) {
            element.setId(node.getId());
        }
        if (node.getZIndex() != null) {
            element.setZIndex(node.getZIndex());
        }
        if (node.getColor() != null) {
            element.setColor(ColorParser.parse(node.getColor(), path + ".color"));
        }
        if (node.getAlpha() != null) {
            element.setAlpha(node.getAlpha());
        }
        if (node.getRotate() != null) {
            element.setRotate(node.getRotate());
        }
        if (node.getPosition() != null && !node.getPosition().isNull()) {
            element.setPosition(PositionParser.parse(node.getPosition(), path + ".position"));
        }
        if (node.getGradient() != null) {
            element.setGradient(buildGradient(node.getGradient(), path + ".gradient"));
        }
        if (node.getShadow() != null) {
            element.setShadow(buildShadow(node.getShadow(), path + ".shadow"));
        }
    }

    /**
     * 加载模板图片
     *
     * @param src  图片地址，支持 http(s)、classpath 与本地文件
     * @param path 字段路径
     * @return 图片
     */
    public static BufferedImage loadImage(String src, String path) {
        try {
            if (src.startsWith("http://") || src.startsWith("https://")) {
                return ImageUtils.loadUrl(src);
            }
            if (src.startsWith("classpath:")) {
                String resource = src.substring("classpath:".length());
                ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
                if (classLoader == null) {
                    classLoader = ElementSupport.class.getClassLoader();
                }
                try (InputStream inputStream = classLoader.getResourceAsStream(resource)) {
                    if (inputStream == null) {
                        throw new TemplateException(path, "classpath image not found: " + resource);
                    }
                    BufferedImage image = ImageIO.read(inputStream);
                    if (image == null) {
                        throw new TemplateException(path, "unsupported image content: " + src);
                    }
                    return image;
                }
            }
            return ImageUtils.loadFile(new File(src));
        } catch (TemplateException e) {
            throw e;
        } catch (Exception e) {
            throw new TemplateException(path, "failed to load image: " + src, e);
        }
    }

    /**
     * 将嵌套元素对象转换为元素节点
     *
     * @param value 嵌套元素对象
     * @param path  字段路径
     * @return 元素节点
     */
    public static ElementNode toElementNode(Object value, String path) {
        if (!(value instanceof Map)) {
            throw new TemplateException(path, "element must be an object");
        }
        return OBJECT_MAPPER.convertValue(value, ElementNode.class);
    }

    /**
     * 解析圆角字段，支持数字与四角对象
     *
     * @param value 圆角字段
     * @param path  字段路径
     * @return 圆角
     */
    public static CornerRadius parseCornerRadius(Object value, String path) {
        if (value instanceof Number) {
            // 数字表示四角统一圆角
            return CornerRadius.of(((Number) value).intValue());
        }
        if (value instanceof Map) {
            // 对象按四角分别解析，未提供的角默认取 0
            @SuppressWarnings("unchecked")
            Map<String, Object> radius = (Map<String, Object>) value;
            return CornerRadius.of(marginInt(radius, "topLeft", path), marginInt(radius, "topRight", path),
                    marginInt(radius, "bottomRight", path), marginInt(radius, "bottomLeft", path));
        }
        throw new TemplateException(path, "cornerRadius must be a number or object");
    }

    private static int marginInt(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (value == null) {
            // 未提供的圆角默认取 0
            return 0;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).intValue();
    }

    /**
     * 从任意字段值解析边距
     *
     * @param value 边距字段，支持数字、对象与数组
     * @param path  字段路径
     * @return 边距
     */
    public static Margin parseMargin(Object value, String path) {
        return PositionParser.parseMargin(OBJECT_MAPPER.valueToTree(value), path);
    }

    private static String normalizeEnum(String value) {
        return value.trim().replace("_", "").toUpperCase(Locale.ROOT);
    }
}
