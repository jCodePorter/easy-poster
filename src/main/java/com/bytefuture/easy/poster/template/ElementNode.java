package com.bytefuture.easy.poster.template;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 模板元素节点，通用字段由本类承载，元素专属字段放入 properties
 *
 * @author biaoy
 * @since 0.3.0
 */
@Getter
@Setter
@ToString
public class ElementNode {

    /**
     * 元素类型，必填
     */
    private String type;

    /**
     * 元素标识，可选
     */
    private String id;

    /**
     * 绘制层级，可选
     */
    private Integer zIndex;

    /**
     * 定位，支持字符串或对象
     */
    private JsonNode position;

    /**
     * 透明度，0-1
     */
    private Float alpha;

    /**
     * 旋转角度
     */
    private Integer rotate;

    /**
     * 主色
     */
    private String color;

    /**
     * 渐变填充
     */
    private GradientNode gradient;

    /**
     * 阴影
     */
    private ShadowNode shadow;

    /**
     * 元素专属字段
     */
    @ToString.Exclude
    private final Map<String, Object> properties = new LinkedHashMap<>();

    /**
     * 获取绘制层级
     *
     * @return 绘制层级
     */
    @JsonProperty("zIndex")
    public Integer getZIndex() {
        return zIndex;
    }

    /**
     * 设置绘制层级
     *
     * @param zIndex 绘制层级
     */
    @JsonProperty("zIndex")
    public void setZIndex(Integer zIndex) {
        this.zIndex = zIndex;
    }

    /**
     * 收集未知字段作为元素专属属性
     *
     * @param key   字段名
     * @param value 字段值
     */
    @JsonAnySetter
    public void setProperty(String key, Object value) {
        properties.put(key, value);
    }

    /**
     * 输出元素专属属性
     *
     * @return 元素专属属性
     */
    @JsonAnyGetter
    public Map<String, Object> getProperties() {
        return properties;
    }
}
