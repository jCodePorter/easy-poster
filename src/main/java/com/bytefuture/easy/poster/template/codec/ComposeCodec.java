package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.ComposeElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.RelativeDirection;
import com.bytefuture.easy.poster.template.ElementNode;

import java.util.List;
import java.util.Map;

/**
 * 组合元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ComposeCodec implements ElementCodec {

    /**
     * 组合元素专属字段
     */
    private static final String[] KEYS = {"base", "children"};

    /**
     * 组合子元素专属字段
     */
    private static final String[] CHILD_KEYS = {"direction", "strict", "follow", "element"};

    @Override
    public String type() {
        return "compose";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        Object base = node.getProperties().get("base");
        if (base == null) {
            throw new TemplateException(path + ".base", "field is required");
        }
        String basePath = path + ".base";
        ComposeElement compose = new ComposeElement(decodeNested(base, basePath, context));

        List<Object> children = ElementSupport.optionalList(node, "children", path);
        if (children != null) {
            for (int i = 0; i < children.size(); i++) {
                applyChild(compose, children.get(i), path + ".children[" + i + "]", context);
            }
        }
        ElementSupport.applyCommon(compose, node, context);
        return compose;
    }

    private void applyChild(ComposeElement compose, Object value, String path, DecodeContext context) {
        Map<String, Object> child = asMap(value, path);
        ElementSupport.checkMapKeys(child, path, context, CHILD_KEYS);

        String directionText = ElementSupport.toStringValue(child.get("direction"), path + ".direction");
        if (directionText == null) {
            throw new TemplateException(path + ".direction", "field is required");
        }
        RelativeDirection direction = ElementSupport.parseEnum(RelativeDirection.class, directionText,
                path + ".direction");
        Object element = child.get("element");
        if (element == null) {
            throw new TemplateException(path + ".element", "field is required");
        }
        AbstractElement<?> childElement = decodeNested(element, path + ".element", context);
        boolean strict = mapBoolean(child, "strict", path, true);
        boolean follow = mapBoolean(child, "follow", path, false);
        if (follow) {
            compose.follow(childElement, direction, strict);
        } else {
            compose.next(childElement, direction, strict);
        }
    }

    private AbstractElement<?> decodeNested(Object value, String path, DecodeContext context) {
        ElementNode childNode = ElementSupport.toElementNode(value, path);
        IElement element = context.getRegistry().decode(childNode, context.withPath(path));
        if (!(element instanceof AbstractElement)) {
            throw new TemplateException(path + ".type", "element type can not be composed: " + childNode.getType());
        }
        return (AbstractElement<?>) element;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value, String path) {
        if (!(value instanceof Map)) {
            throw new TemplateException(path, "field must be an object");
        }
        return (Map<String, Object>) value;
    }

    private boolean mapBoolean(Map<String, Object> map, String key, String path, boolean defaultValue) {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Boolean)) {
            throw new TemplateException(path + "." + key, "field must be a boolean");
        }
        return (Boolean) value;
    }
}
