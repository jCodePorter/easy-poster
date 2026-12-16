package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.FlexContainer;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import com.bytefuture.easy.poster.template.ElementNode;

/**
 * Flex 容器元素编解码器
 *
 * @author biaoy
 * @since 0.4.0
 */
public class FlexCodec extends ContainerCodec {

    /**
     * Flex 容器专属字段
     */
    private static final String[] FLEX_KEYS = {"direction", "gap", "justify", "align", "wrap"};

    @Override
    public String type() {
        return "flex";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, keysWith(FLEX_KEYS));

        int width = requiredPositiveInt(node, "width", path);
        int height = requiredPositiveInt(node, "height", path);
        FlexContainer container = FlexContainer.of(width, height);
        applyContainer(container, node, context, width, height);

        // Flex 专属字段均为可选，未配置时沿用容器的默认布局参数
        FlexDirection direction = ElementSupport.optionalEnum(FlexDirection.class, node, "direction", path);
        if (direction != null) {
            container.setDirection(direction);
        }
        Integer gap = ElementSupport.optionalInt(node, "gap", path);
        if (gap != null) {
            if (gap < 0) {
                throw new TemplateException(path + ".gap", "gap can not be negative");
            }
            container.setGap(gap);
        }
        JustifyContent justify = ElementSupport.optionalEnum(JustifyContent.class, node, "justify", path);
        if (justify != null) {
            container.setJustifyContent(justify);
        }
        ItemAlign align = ElementSupport.optionalEnum(ItemAlign.class, node, "align", path);
        if (align != null) {
            container.setAlignItems(align);
        }
        Boolean wrap = ElementSupport.optionalBoolean(node, "wrap", path);
        if (wrap != null) {
            container.setWrap(wrap);
        }
        decodeChildren(container, node, context);
        return container;
    }
}
