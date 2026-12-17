package com.bytefuture.easy.poster.model;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.tool.support.ColorUtils;
import lombok.Getter;

import java.awt.Color;

/**
 * 文本描边样式
 *
 * @author biaoy
 * @since 0.4.1
 */
@Getter
public class TextStroke {

    /**
     * 描边颜色
     */
    private final Color color;

    /**
     * 描边线宽（总宽，向轮廓内外各扩展一半）
     */
    private final int width;

    private TextStroke(Color color, int width) {
        this.color = color;
        this.width = width;
    }

    /**
     * 创建文本描边样式
     *
     * @param color 描边颜色
     * @param width 描边线宽，必须大于 0
     * @return 文本描边样式
     */
    public static TextStroke of(Color color, int width) {
        if (color == null) {
            throw new PosterException("text stroke color can not be null");
        }
        if (width <= 0) {
            throw new PosterException("text stroke width must be greater than 0");
        }
        return new TextStroke(color, width);
    }

    /**
     * 创建文本描边样式
     *
     * @param colorHex 描边颜色十六进制值
     * @param width    描边线宽，必须大于 0
     * @return 文本描边样式
     */
    public static TextStroke of(String colorHex, int width) {
        if (colorHex == null) {
            throw new PosterException("text stroke color can not be null");
        }
        return of(ColorUtils.hexToColor(colorHex), width);
    }
}
