package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.chart.base.ChartData;
import com.bytefuture.easy.poster.element.chart.base.ChartSeries;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;

import java.awt.Color;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

/**
 * 图表编解码支持方法
 *
 * @author biaoy
 * @since 0.3.0
 */
public final class ChartSupport {

    private ChartSupport() {
    }

    /**
     * 读取必填分类数组
     *
     * @param node 元素节点
     * @param path 元素路径
     * @return 分类列表
     */
    public static List<String> requiredCategories(ElementNode node, String path) {
        List<Object> values = ElementSupport.optionalList(node, "categories", path);
        if (values == null || values.isEmpty()) {
            throw new TemplateException(path + ".categories", "field is required and can not be empty");
        }
        List<String> categories = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            Object item = values.get(i);
            if (!(item instanceof String)) {
                throw new TemplateException(path + ".categories[" + i + "]", "category must be a string");
            }
            categories.add((String) item);
        }
        return categories;
    }

    /**
     * 读取必填数据系列
     *
     * @param node    元素节点
     * @param path    元素路径
     * @param context 解码上下文
     * @return 数据系列列表
     */
    public static List<ChartSeries> requiredSeries(ElementNode node, String path, DecodeContext context) {
        List<Object> values = ElementSupport.optionalList(node, "series", path);
        if (values == null || values.isEmpty()) {
            throw new TemplateException(path + ".series", "field is required and can not be empty");
        }
        List<ChartSeries> seriesList = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            seriesList.add(parseSeries(values.get(i), path + ".series[" + i + "]", context));
        }
        return seriesList;
    }

    /**
     * 读取必填图表数据项
     *
     * @param node    元素节点
     * @param key     字段名
     * @param path    元素路径
     * @param context 解码上下文
     * @return 图表数据列表
     */
    public static List<ChartData> requiredChartData(ElementNode node, String key, String path, DecodeContext context) {
        List<Object> values = ElementSupport.optionalList(node, key, path);
        if (values == null || values.isEmpty()) {
            throw new TemplateException(path + "." + key, "field is required and can not be empty");
        }
        List<ChartData> dataList = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            dataList.add(parseChartData(values.get(i), path + "." + key + "[" + i + "]", context));
        }
        return dataList;
    }

    /**
     * 读取内边距
     *
     * @param node    元素节点
     * @param path    元素路径
     * @param context 解码上下文
     * @return 内边距，不存在时返回 null
     */
    public static Insets optionalPadding(ElementNode node, String path, DecodeContext context) {
        Map<String, Object> map = ElementSupport.optionalMap(node, "padding", path);
        if (map == null) {
            return null;
        }
        ElementSupport.checkMapKeys(map, path + ".padding", context, "top", "right", "bottom", "left");
        return new Insets(mapInt(map, "top", path + ".padding"), mapInt(map, "left", path + ".padding"),
                mapInt(map, "bottom", path + ".padding"), mapInt(map, "right", path + ".padding"));
    }

    /**
     * 读取数值范围
     *
     * @param node    元素节点
     * @param path    元素路径
     * @param context 解码上下文
     * @return 最小值与最大值，不存在时返回 null
     */
    public static Double[] optionalValueRange(ElementNode node, String path, DecodeContext context) {
        Map<String, Object> map = ElementSupport.optionalMap(node, "valueRange", path);
        if (map == null) {
            return null;
        }
        ElementSupport.checkMapKeys(map, path + ".valueRange", context, "min", "max");
        return new Double[]{mapDouble(map, "min", path + ".valueRange"), mapDouble(map, "max", path + ".valueRange")};
    }

    /**
     * 读取调色板
     *
     * @param node 元素节点
     * @param path 元素路径
     * @return 颜色列表，不存在时返回 null
     */
    public static List<Color> optionalPalette(ElementNode node, String path) {
        List<Object> values = ElementSupport.optionalList(node, "palette", path);
        if (values == null) {
            return null;
        }
        List<Color> colors = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            Object item = values.get(i);
            if (!(item instanceof String)) {
                throw new TemplateException(path + ".palette[" + i + "]", "palette item must be a color string");
            }
            colors.add(ColorParser.parse((String) item, path + ".palette[" + i + "]"));
        }
        return colors;
    }

    /**
     * 字段存在时应用整数配置
     *
     * @param node     元素节点
     * @param key      字段名
     * @param path     元素路径
     * @param consumer 配置动作
     */
    public static void ifPresentInt(ElementNode node, String key, String path, IntConsumer consumer) {
        Integer value = ElementSupport.optionalInt(node, key, path);
        if (value != null) {
            consumer.accept(value);
        }
    }

    /**
     * 字段存在时应用浮点配置
     *
     * @param node     元素节点
     * @param key      字段名
     * @param path     元素路径
     * @param consumer 配置动作
     */
    public static void ifPresentDouble(ElementNode node, String key, String path, DoubleConsumer consumer) {
        Double value = ElementSupport.optionalDouble(node, key, path);
        if (value != null) {
            consumer.accept(value);
        }
    }

    /**
     * 字段存在时应用布尔配置
     *
     * @param node     元素节点
     * @param key      字段名
     * @param path     元素路径
     * @param consumer 配置动作
     */
    public static void ifPresentBoolean(ElementNode node, String key, String path, Consumer<Boolean> consumer) {
        Boolean value = ElementSupport.optionalBoolean(node, key, path);
        if (value != null) {
            consumer.accept(value);
        }
    }

    /**
     * 字段存在时应用字符串配置
     *
     * @param node     元素节点
     * @param key      字段名
     * @param path     元素路径
     * @param consumer 配置动作
     */
    public static void ifPresentString(ElementNode node, String key, String path, Consumer<String> consumer) {
        String value = ElementSupport.optionalString(node, key, path);
        if (value != null) {
            consumer.accept(value);
        }
    }

    /**
     * 字段存在时应用颜色配置
     *
     * @param node     元素节点
     * @param key      字段名
     * @param path     元素路径
     * @param consumer 配置动作
     */
    public static void ifPresentColor(ElementNode node, String key, String path, Consumer<Color> consumer) {
        String value = ElementSupport.optionalString(node, key, path);
        if (value != null) {
            consumer.accept(ColorParser.parse(value, path + "." + key));
        }
    }

    /**
     * 字段存在时应用枚举配置
     *
     * @param type     枚举类型
     * @param node     元素节点
     * @param key      字段名
     * @param path     元素路径
     * @param consumer 配置动作
     * @param <E>      枚举类型
     */
    public static <E extends Enum<E>> void ifPresentEnum(Class<E> type, ElementNode node, String key,
                                                         String path, Consumer<E> consumer) {
        E value = ElementSupport.optionalEnum(type, node, key, path);
        if (value != null) {
            consumer.accept(value);
        }
    }

    private static ChartSeries parseSeries(Object value, String path, DecodeContext context) {
        Map<String, Object> map = asMap(value, path);
        ElementSupport.checkMapKeys(map, path, context, "name", "values", "color");
        String name = ElementSupport.toStringValue(map.get("name"), path + ".name");
        List<Double> values = toNumberList(map.get("values"), path + ".values");
        ChartSeries series = ChartSeries.of(name, values);
        String color = ElementSupport.toStringValue(map.get("color"), path + ".color");
        if (color != null) {
            series.setColor(ColorParser.parse(color, path + ".color"));
        }
        return series;
    }

    private static ChartData parseChartData(Object value, String path, DecodeContext context) {
        Map<String, Object> map = asMap(value, path);
        ElementSupport.checkMapKeys(map, path, context, "name", "value", "color");
        String name = ElementSupport.toStringValue(map.get("name"), path + ".name");
        if (name == null) {
            throw new TemplateException(path + ".name", "field is required");
        }
        Object rawValue = map.get("value");
        if (!(rawValue instanceof Number)) {
            throw new TemplateException(path + ".value", "field is required and must be a number");
        }
        String color = ElementSupport.toStringValue(map.get("color"), path + ".color");
        if (color == null) {
            return ChartData.of(name, (Number) rawValue);
        }
        return ChartData.of(name, (Number) rawValue, ColorParser.parse(color, path + ".color"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value, String path) {
        if (!(value instanceof Map)) {
            throw new TemplateException(path, "field must be an object");
        }
        return (Map<String, Object>) value;
    }

    private static List<Double> toNumberList(Object value, String path) {
        if (!(value instanceof List)) {
            throw new TemplateException(path, "field is required and must be an array");
        }
        List<?> list = (List<?>) value;
        List<Double> numbers = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (!(item instanceof Number)) {
                throw new TemplateException(path + "[" + i + "]", "array item must be a number");
            }
            numbers.add(((Number) item).doubleValue());
        }
        return numbers;
    }

    private static int mapInt(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (value == null) {
            return 0;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).intValue();
    }

    private static Double mapDouble(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field must be a number");
        }
        return ((Number) value).doubleValue();
    }
}
