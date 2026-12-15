package com.bytefuture.easy.poster.template;

import com.bytefuture.easy.poster.exception.TemplateException;

import java.awt.Color;

/**
 * 模板颜色解析器
 *
 * @author biaoy
 * @since 0.3.0
 */
public final class ColorParser {

    private ColorParser() {
    }

    /**
     * 解析颜色，支持 #RRGGBB 与 #AARRGGBB
     *
     * @param value 颜色字符串
     * @param path  模板字段路径
     * @return 颜色，入参为 null 时返回 null
     */
    public static Color parse(String value, String path) {
        if (value == null) {
            return null;
        }
        String text = value.trim();
        if (text.isEmpty()) {
            throw new TemplateException(path, "color can not be empty");
        }
        if (!text.startsWith("#")) {
            throw new TemplateException(path, "color must start with '#': " + value);
        }
        String hex = text.substring(1);
        if (hex.length() == 6) {
            return new Color(parseChannel(hex, 0, path), parseChannel(hex, 2, path), parseChannel(hex, 4, path));
        }
        if (hex.length() == 8) {
            int alpha = parseChannel(hex, 0, path);
            int red = parseChannel(hex, 2, path);
            int green = parseChannel(hex, 4, path);
            int blue = parseChannel(hex, 6, path);
            return new Color(red, green, blue, alpha);
        }
        throw new TemplateException(path, "color must be #RRGGBB or #AARRGGBB: " + value);
    }

    private static int parseChannel(String hex, int start, String path) {
        try {
            return Integer.parseInt(hex.substring(start, start + 2), 16);
        } catch (NumberFormatException e) {
            throw new TemplateException(path, "invalid color: #" + hex, e);
        }
    }
}
