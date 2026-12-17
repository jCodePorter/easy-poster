package com.bytefuture.easy.poster.model;

import com.bytefuture.easy.tool.support.ColorUtils;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 全局配置
 *
 * @author biaoy
 * @since 2025/04/07
 */
@Getter
@Setter
public class Config {

    /**
     * 文本对齐方式，默认居中对齐
     */
    private BaseLine baseLine = BaseLine.BASE_LINE;

    /**
     * 颜色，默认为黑色（用于字体颜色、填充颜色等）
     */
    private Color color = Color.BLACK;

    /**
     * 字体名称，默认为微软雅黑
     */
    private String fontName = "微软雅黑";

    /**
     * 字体样式，加粗，斜体，比如：Font.BOLD, Font.ITALIC，或者 Font.BOLD | Font.ITALIC
     */
    private int fontStyle = Font.PLAIN;

    /**
     * 字体大小，默认12pt
     */
    private int fontSize = 12;

    /**
     * 自定义字体
     */
    private Font font;

    /**
     * 行高
     */
    private Integer lineHeight;

    /**
     * 可选字体目录，null 或空白表示不加载
     */
    private String fontDir;

    /**
     * 可选回退字体名称有序列表
     */
    private List<String> fontFallback = new ArrayList<>();

    /**
     * 设置回退字体名称列表
     * 防御性拷贝并忽略 null 与空白项
     *
     * @param fontFallback 回退字体名称列表
     */
    public void setFontFallback(List<String> fontFallback) {
        List<String> copy = new ArrayList<>();
        if (fontFallback != null) {
            for (String name : fontFallback) {
                if (name != null && !name.trim().isEmpty()) {
                    copy.add(name.trim());
                }
            }
        }
        this.fontFallback = Collections.unmodifiableList(copy);
    }

    public void setColor(String color) {
        this.color = ColorUtils.hexToColor(color);
    }

    public void setColor(Color color) {
        this.color = color;
    }
}
