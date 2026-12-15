package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.special.QrCodeElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.template.ElementNode;

/**
 * 二维码元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class QrCodeCodec implements ElementCodec {

    /**
     * 二维码元素专属字段
     */
    private static final String[] KEYS = {"content", "width", "height"};

    @Override
    public String type() {
        return "qrcode";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        String content = ElementSupport.requiredString(node, "content", path);
        int width = ElementSupport.requiredInt(node, "width", path);
        int height = ElementSupport.requiredInt(node, "height", path);
        if (width <= 0 || height <= 0) {
            throw new TemplateException(path, "width and height must be greater than 0");
        }
        QrCodeElement element = new QrCodeElement(content, width, height);
        ElementSupport.applyCommon(element, node, context);
        return element;
    }
}
