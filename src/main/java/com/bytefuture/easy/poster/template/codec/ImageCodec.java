package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.ImageElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.ClipShape;
import com.bytefuture.easy.poster.template.ColorParser;
import com.bytefuture.easy.poster.template.ElementNode;
import com.bytefuture.easy.poster.utils.ImageUtils;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * 图片元素编解码器
 *
 * @author biaoy
 * @since 0.3.0
 */
public class ImageCodec implements ElementCodec {

    /**
     * 图片元素专属字段
     */
    private static final String[] KEYS = {
            "src", "width", "height", "crop", "roundCorner", "clip", "border", "overlayGradient"
    };

    @Override
    public String type() {
        return "image";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, KEYS);

        String src = ElementSupport.requiredString(node, "src", path);
        BufferedImage image = ElementSupport.loadImage(src, path + ".src");

        String crop = ElementSupport.optionalString(node, "crop", path);
        if (crop != null) {
            image = ImageUtils.crop(image, crop);
        }
        Integer roundCorner = ElementSupport.optionalInt(node, "roundCorner", path);
        if (roundCorner != null) {
            image = ImageUtils.roundedCorner(image, roundCorner);
        }

        Integer width = ElementSupport.optionalInt(node, "width", path);
        Integer height = ElementSupport.optionalInt(node, "height", path);
        if ((width == null) != (height == null)) {
            throw new TemplateException(path, "width and height must be provided together");
        }
        ImageElement element = width == null
                ? new ImageElement(image, image.getWidth(), image.getHeight())
                : new ImageElement(image, width, height);
        element.setSource(src);

        Map<String, Object> clip = ElementSupport.optionalMap(node, "clip", path);
        if (clip != null) {
            applyClip(element, clip, path + ".clip", context);
        }
        Map<String, Object> border = ElementSupport.optionalMap(node, "border", path);
        if (border != null) {
            applyBorder(element, border, path + ".border");
        }
        Map<String, Object> overlayGradient = ElementSupport.optionalMap(node, "overlayGradient", path);
        if (overlayGradient != null) {
            ElementSupport.checkMapKeys(overlayGradient, path + ".overlayGradient", context,
                    "colors", "direction", "type", "fractions");
            element.setOverlayGradient(ElementSupport.buildGradient(overlayGradient, path + ".overlayGradient"));
        }
        ElementSupport.applyCommon(element, node, context);
        return element;
    }

    private void applyClip(ImageElement element, Map<String, Object> clip, String path, DecodeContext context) {
        ElementSupport.checkMapKeys(clip, path, context, "shape", "radius");
        String shape = ElementSupport.toStringValue(clip.get("shape"), path + ".shape");
        if (shape == null) {
            throw new TemplateException(path + ".shape", "field is required");
        }
        ClipShape clipShape = ElementSupport.parseEnum(ClipShape.class, shape, path + ".shape");
        if (clipShape == ClipShape.CIRCLE) {
            element.setClipCircle();
        } else {
            Object radius = clip.get("radius");
            int clipRadius = radius instanceof Number ? ((Number) radius).intValue() : 0;
            element.setClipRoundedRect(clipRadius);
        }
    }

    private void applyBorder(ImageElement element, Map<String, Object> border, String path) {
        Object size = border.get("size");
        if (size != null) {
            if (!(size instanceof Number)) {
                throw new TemplateException(path + ".size", "field must be a number");
            }
            element.setBorderSize(((Number) size).intValue());
        }
        String color = ElementSupport.toStringValue(border.get("color"), path + ".color");
        if (color != null) {
            element.setBorderColor(ColorParser.parse(color, path + ".color"));
        }
    }
}
