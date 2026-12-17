package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.basic.ImageElement;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.ClipShape;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.ImageFilter;
import com.bytefuture.easy.poster.options.Fit;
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
            "src", "width", "height", "crop", "roundCorner", "clip", "border", "overlayGradient",
            "fit", "cornerRadius", "filter"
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

        Fit fit = ElementSupport.optionalEnum(Fit.class, node, "fit", path);
        if (fit != null) {
            element.setFit(fit);
        }

        Object cornerRadiusValue = node.getProperties().get("cornerRadius");
        if (cornerRadiusValue != null) {
            if (node.getProperties().get("clip") != null || roundCorner != null) {
                throw new TemplateException(path + ".cornerRadius",
                        "cornerRadius can not be used with clip or roundCorner");
            }
            if (cornerRadiusValue instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> radiusMap = (Map<String, Object>) cornerRadiusValue;
                ElementSupport.checkMapKeys(radiusMap, path + ".cornerRadius", context,
                        "topLeft", "topRight", "bottomRight", "bottomLeft");
            }
            CornerRadius cornerRadius = ElementSupport.parseCornerRadius(cornerRadiusValue, path + ".cornerRadius");
            if (cornerRadius.getTopLeft() < 0 || cornerRadius.getTopRight() < 0
                    || cornerRadius.getBottomRight() < 0 || cornerRadius.getBottomLeft() < 0) {
                throw new TemplateException(path + ".cornerRadius", "cornerRadius must not be negative");
            }
            element.setCornerRadius(cornerRadius);
        }

        Map<String, Object> filterMap = ElementSupport.optionalMap(node, "filter", path);
        if (filterMap != null) {
            element.setFilter(parseFilter(filterMap, path + ".filter", context));
        }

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

    private ImageFilter parseFilter(Map<String, Object> map, String path, DecodeContext context) {
        ElementSupport.checkMapKeys(map, path, context, "blurRadius", "grayscale", "brightness", "contrast");
        ImageFilter filter = ImageFilter.of();
        Object blurValue = map.get("blurRadius");
        if (blurValue != null) {
            if (!(blurValue instanceof Number)) {
                throw new TemplateException(path + ".blurRadius", "field must be a number");
            }
            int blurRadius = ((Number) blurValue).intValue();
            if (blurRadius < 0 || blurRadius > ImageFilter.MAX_BLUR_RADIUS) {
                throw new TemplateException(path + ".blurRadius",
                        "blurRadius must be between 0 and " + ImageFilter.MAX_BLUR_RADIUS);
            }
            filter.setBlurRadius(blurRadius);
        }
        Object grayscaleValue = map.get("grayscale");
        if (grayscaleValue != null) {
            if (!(grayscaleValue instanceof Boolean)) {
                throw new TemplateException(path + ".grayscale", "field must be a boolean");
            }
            filter.setGrayscale((Boolean) grayscaleValue);
        }
        Object brightnessValue = map.get("brightness");
        if (brightnessValue != null) {
            if (!(brightnessValue instanceof Number)) {
                throw new TemplateException(path + ".brightness", "field must be a number");
            }
            float brightness = ((Number) brightnessValue).floatValue();
            if (Float.isNaN(brightness) || brightness < -1F || brightness > 1F) {
                throw new TemplateException(path + ".brightness", "brightness must be between -1 and 1");
            }
            filter.setBrightness(brightness);
        }
        Object contrastValue = map.get("contrast");
        if (contrastValue != null) {
            if (!(contrastValue instanceof Number)) {
                throw new TemplateException(path + ".contrast", "field must be a number");
            }
            float contrast = ((Number) contrastValue).floatValue();
            if (Float.isNaN(contrast) || contrast < -1F || contrast > 1F) {
                throw new TemplateException(path + ".contrast", "contrast must be between -1 and 1");
            }
            filter.setContrast(contrast);
        }
        return filter;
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
