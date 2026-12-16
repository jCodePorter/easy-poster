package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.ContainerElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 通用容器元素编解码器
 *
 * @author biaoy
 * @since 0.4.0
 */
public class ContainerCodec implements ElementCodec {

    /**
     * 容器元素专属字段
     */
    protected static final String[] CONTAINER_KEYS = {
            "width", "height", "padding", "border", "cornerRadius", "clip", "children"
    };

    @Override
    public String type() {
        return "container";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, CONTAINER_KEYS);

        int width = requiredPositiveInt(node, "width", path);
        int height = requiredPositiveInt(node, "height", path);
        ContainerElement<?> container = ContainerElement.of(width, height);
        applyContainer(container, node, context, width, height);
        decodeChildren(container, node, context);
        return container;
    }

    /**
     * 合并容器字段与扩展字段
     *
     * @param extraKeys 扩展字段
     * @return 完整字段列表
     */
    protected static String[] keysWith(String... extraKeys) {
        String[] keys = Arrays.copyOf(CONTAINER_KEYS, CONTAINER_KEYS.length + extraKeys.length);
        System.arraycopy(extraKeys, 0, keys, CONTAINER_KEYS.length, extraKeys.length);
        return keys;
    }

    /**
     * 读取必填正整数并校验大于 0
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 整数值
     */
    protected int requiredPositiveInt(ElementNode node, String key, String path) {
        int value = ElementSupport.requiredInt(node, key, path);
        if (value <= 0) {
            throw new TemplateException(path + "." + key, "field must be greater than 0");
        }
        return value;
    }

    /**
     * 读取可选正整数并校验大于 0
     *
     * @param node 元素节点
     * @param key  字段名
     * @param path 元素路径
     * @return 整数值，不存在时返回 null
     */
    protected Integer optionalPositiveInt(ElementNode node, String key, String path) {
        Integer value = ElementSupport.optionalInt(node, key, path);
        if (value != null && value <= 0) {
            throw new TemplateException(path + "." + key, "field must be greater than 0");
        }
        return value;
    }

    /**
     * 应用容器通用字段
     *
     * @param container 容器元素
     * @param node      元素节点
     * @param context   解码上下文
     * @param width     容器宽度
     * @param height    容器高度
     */
    protected void applyContainer(ContainerElement<?> container, ElementNode node, DecodeContext context,
                                  int width, int height) {
        String path = context.getPath();
        ElementSupport.applyCommon(container, node, context);

        Object paddingValue = node.getProperties().get("padding");
        if (paddingValue != null) {
            Margin padding = ElementSupport.parseMargin(paddingValue, path + ".padding");
            // 内边距不可为负，且扣除后内容区宽高仍须大于 0
            if (padding.getMarginLeft() < 0 || padding.getMarginTop() < 0
                    || padding.getMarginRight() < 0 || padding.getMarginBottom() < 0) {
                throw new TemplateException(path + ".padding", "padding can not be negative");
            }
            int contentWidth = width - padding.getMarginLeft() - padding.getMarginRight();
            int contentHeight = height - padding.getMarginTop() - padding.getMarginBottom();
            if (contentWidth <= 0 || contentHeight <= 0) {
                throw new TemplateException(path + ".padding", "content area must be greater than 0");
            }
            container.setPadding(padding);
        }

        Object cornerRadius = node.getProperties().get("cornerRadius");
        if (cornerRadius != null) {
            CornerRadius radius = ElementSupport.parseCornerRadius(cornerRadius, path + ".cornerRadius");
            container.setCornerRadius(radius);
        }

        Map<String, Object> border = ElementSupport.optionalMap(node, "border", path);
        if (border != null) {
            applyBorder(container, border, path + ".border", context);
        }

        Boolean clip = ElementSupport.optionalBoolean(node, "clip", path);
        if (clip != null) {
            container.setClipContent(clip);
        }
    }

    private void applyBorder(ContainerElement<?> container, Map<String, Object> border, String path,
                             DecodeContext context) {
        ElementSupport.checkMapKeys(border, path, context, "size", "color", "style");
        Object size = border.get("size");
        if (size != null) {
            if (!(size instanceof Number)) {
                throw new TemplateException(path + ".size", "field must be a number");
            }
            int borderSize = ((Number) size).intValue();
            if (borderSize < 0) {
                throw new TemplateException(path + ".size", "field can not be negative");
            }
            container.setBorderSize(borderSize);
        }
        String color = ElementSupport.toStringValue(border.get("color"), path + ".color");
        if (color != null) {
            container.setBorderColor(ColorParser.parse(color, path + ".color"));
        }
        String style = ElementSupport.toStringValue(border.get("style"), path + ".style");
        if (style != null) {
            container.setBorderStyle(ElementSupport.parseEnum(LineStyle.class, style, path + ".style"));
        }
    }

    /**
     * 递归解码并添加子元素
     *
     * @param container 容器元素
     * @param node      元素节点
     * @param context   解码上下文
     */
    protected void decodeChildren(ContainerElement<?> container, ElementNode node, DecodeContext context) {
        String path = context.getPath();
        List<Object> children = ElementSupport.optionalList(node, "children", path);
        if (children == null) {
            return;
        }
        for (int i = 0; i < children.size(); i++) {
            String childPath = path + ".children[" + i + "]";
            ElementNode childNode = ElementSupport.toElementNode(children.get(i), childPath);
            // 通过注册表递归解码子元素，容器内只允许放置 AbstractElement
            IElement child = context.getRegistry().decode(childNode, context.withPath(childPath));
            if (!(child instanceof AbstractElement)) {
                throw new TemplateException(childPath + ".type",
                        "element type can not be placed in container: " + childNode.getType());
            }
            container.addChild((AbstractElement<?>) child);
        }
    }
}
