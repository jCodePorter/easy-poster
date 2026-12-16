package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.AbstractRepeatableElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.RepeatElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.Map;

/**
 * 平铺元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class RepeatCodec implements ElementCodec {

    /**
     * 平铺元素专属字段
     */
    private static final String[] KEYS = {"element", "xInterval", "yInterval", "layout"};

    /**
     * 自定义布局专属字段
     */
    private static final String[] LAYOUT_KEYS = {"rows", "cols", "margin"};

    @Override
    public String type() {
        return "repeat";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        Object value = node.getProperties().get("element");
        if (value == null) {
            throw new TemplateException(path + ".element", "field is required");
        }
        String elementPath = path + ".element";
        ElementNode childNode = ElementSupport.toElementNode(value, elementPath);
        IElement element = context.getRegistry().decode(childNode, context.withPath(elementPath));
        if (!(element instanceof AbstractRepeatableElement)) {
            throw new TemplateException(elementPath + ".type", "element type can not be repeated: " + childNode.getType());
        }
        RepeatElement repeat = new RepeatElement((AbstractRepeatableElement<?>) element);
        // RepeatElement 独立于 AbstractElement，需要单独回填通用标识与绘制层级
        if (node.getId() != null) {
            repeat.setId(node.getId());
        }
        if (node.getZIndex() != null) {
            repeat.setZIndex(node.getZIndex());
        }

        ChartSupport.ifPresentInt(node, "xInterval", path, repeat::setXInterval);
        ChartSupport.ifPresentInt(node, "yInterval", path, repeat::setYInterval);
        applyLayout(repeat, node, path, context);
        return repeat;
    }

    private void applyLayout(RepeatElement repeat, ElementNode node, String path, DecodeContext context) {
        Map<String, Object> layout = ElementSupport.optionalMap(node, "layout", path);
        if (layout == null) {
            return;
        }
        String layoutPath = path + ".layout";
        ElementSupport.checkMapKeys(layout, layoutPath, context, LAYOUT_KEYS);
        int rows = requiredPositiveInt(layout, "rows", layoutPath);
        int cols = requiredPositiveInt(layout, "cols", layoutPath);
        Object marginValue = layout.get("margin");
        Margin margin = marginValue == null ? null : ElementSupport.parseMargin(marginValue, layoutPath + ".margin");
        repeat.setLayout(rows, cols, margin);
    }

    private int requiredPositiveInt(Map<String, Object> map, String key, String path) {
        Object value = map.get(key);
        if (!(value instanceof Number)) {
            throw new TemplateException(path + "." + key, "field is required and must be a number");
        }
        int number = ((Number) value).intValue();
        if (number <= 0) {
            throw new TemplateException(path + "." + key, "field must be greater than 0");
        }
        return number;
    }
}
