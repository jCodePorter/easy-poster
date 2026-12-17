package com.bytefuture.easy.poster.element.basic.text.style;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.model.*;
import com.bytefuture.easy.tool.support.ColorUtils;
import lombok.Getter;

import java.awt.*;

/**
 * 文本块级默认样式。
 * 除了基础字体颜色属性外，还负责承载基线、对齐与换行等布局参数。
 */
@Getter
public class TextBlockStyle extends BaseTextStyle {

    /**
     * 字体
     */
    private Font font;

    /**
     * 基线
     */
    private BaseLine baseLine = BaseLine.BASE_LINE;

    /**
     * 文本对齐方式
     */
    private TextAlign textAlign = TextAlign.LEFT;

    /**
     * 是否自动换行，设置文本最大宽度
     */
    private int maxTextWidth = 0;

    /**
     * 行高
     */
    private Integer lineHeight;

    /**
     * 最大行数
     */
    private Integer maxLines;

    /**
     * 文本超出最大行数后的处理方式
     */
    private TextOverflow textOverflow = TextOverflow.CLIP;

    /**
     * 书写模式
     */
    private WritingMode writingMode = WritingMode.HORIZONTAL;

    /**
     * 竖排列方向（仅在 VERTICAL 模式下生效）
     */
    private ColumnDirection columnDirection = ColumnDirection.RIGHT_TO_LEFT;

    /**
     * 竖排列间距（列与列之间的左右留白，仅在 VERTICAL 模式下生效）
     */
    private int columnSpacing = 10;

    /**
     * 竖排最大列高（null=不限制，仅在 VERTICAL 模式下生效）
     */
    private Integer maxVerticalWidth;

    /**
     * 竖排列内对齐方式（仅在 VERTICAL 模式下生效）
     */
    private VerticalAlign verticalAlign = VerticalAlign.TOP;

    /**
     * 是否启用自适应文本（仅对单 TextSpan 横排文本生效）
     */
    private boolean autoFitText = false;

    /**
     * 自适应文本的目标宽度
     */
    private int autoFitTargetWidth;

    /**
     * 自适应文本的最小字体大小
     */
    private int autoFitMinFontSize;

    /**
     * 自适应文本的目标高度（null=仅按宽度自适应）
     */
    private Integer autoFitTargetHeight;

    /**
     * 文本框宽度（null=未设置，按内容或最大文本宽度决定布局宽度）
     */
    private Integer width;

    /**
     * 文本框高度（null=未设置，按内容高度决定布局高度）
     */
    private Integer height;

    /**
     * 文本描边（null=无描边）
     */
    private TextStroke stroke;

    /**
     * 文本断行策略，默认贪心断行
     */
    private LineBreakStrategy lineBreakStrategy = LineBreakStrategy.GREEDY;

    public TextBlockStyle setColor(Color color) {
        if (color == null) {
            throw new PosterException("text color can not be null");
        }
        super.setColor(color);
        return this;
    }

    public TextBlockStyle setColor(String color) {
        return setColor(ColorUtils.hexToColor(color));
    }

    public TextBlockStyle setFontName(String fontName) {
        if (fontName == null) {
            throw new PosterException("fontName can not be null");
        }
        super.setFontName(fontName);
        return this;
    }

    public TextBlockStyle setFontStyle(Integer fontStyle) {
        super.setFontStyle(fontStyle);
        return this;
    }

    public TextBlockStyle setFontSize(Integer fontSize) {
        if (fontSize == null || fontSize <= 0) {
            throw new PosterException("fontSize must be greater than 0");
        }
        super.setFontSize(fontSize);
        return this;
    }

    public TextBlockStyle setFont(String fontName, int fontStyle, int fontSize) {
        setFontName(fontName);
        setFontStyle(fontStyle);
        setFontSize(fontSize);
        this.font = null;
        return this;
    }

    public TextBlockStyle setFont(Font font) {
        if (font == null) {
            throw new PosterException("font can not be null");
        }
        this.font = font;
        return this;
    }

    public TextBlockStyle setBaseLine(BaseLine baseLine) {
        if (baseLine == null) {
            throw new PosterException("baseLine can not be null");
        }
        this.baseLine = baseLine;
        return this;
    }

    public TextBlockStyle setTextAlign(TextAlign textAlign) {
        if (textAlign == null) {
            throw new PosterException("textAlign can not be null");
        }
        this.textAlign = textAlign;
        return this;
    }

    public TextBlockStyle setMaxTextWidth(int maxWidth) {
        if (maxWidth <= 0) {
            throw new PosterException("maxWidth must be greater than 0");
        }
        this.maxTextWidth = maxWidth;
        return this;
    }

    /**
     * 设置块级行高。
     *
     * @param lineHeight 行高，单位为像素，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setLineHeight(Integer lineHeight) {
        if (lineHeight == null || lineHeight <= 0) {
            throw new PosterException("lineHeight must be greater than 0");
        }
        this.lineHeight = lineHeight;
        return this;
    }

    /**
     * 设置最大行数
     *
     * @param maxLines 最大行数，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setMaxLines(Integer maxLines) {
        if (maxLines == null || maxLines <= 0) {
            throw new PosterException("maxLines must be greater than 0");
        }
        this.maxLines = maxLines;
        return this;
    }

    /**
     * 设置超出最大行数后的文本缩略方式
     *
     * @param textOverflow 文本缩略方式
     * @return 当前文本块样式
     */
    public TextBlockStyle setTextOverflow(TextOverflow textOverflow) {
        if (textOverflow == null) {
            throw new PosterException("textOverflow can not be null");
        }
        this.textOverflow = textOverflow;
        return this;
    }

    /**
     * 设置块级文本是否绘制下划线。
     *
     * @param underline 是否绘制下划线
     * @return 当前文本块样式
     */
    public TextBlockStyle setUnderline(Boolean underline) {
        super.setUnderline(underline);
        return this;
    }

    /**
     * 设置块级文本是否绘制删除线。
     *
     * @param strikeThrough 是否绘制删除线
     * @return 当前文本块样式
     */
    public TextBlockStyle setStrikeThrough(Boolean strikeThrough) {
        super.setStrikeThrough(strikeThrough);
        return this;
    }

    /**
     * 设置字间距
     *
     * @param letterSpacing 字间距，单位为像素，必须大于等于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setLetterSpacing(Integer letterSpacing) {
        if (letterSpacing != null && letterSpacing < 0) {
            throw new PosterException("letterSpacing must be greater than or equal to 0");
        }
        super.setLetterSpacing(letterSpacing);
        return this;
    }

    /**
     * 设置书写模式
     *
     * @param writingMode 书写模式
     * @return 当前文本块样式
     */
    public TextBlockStyle setWritingMode(WritingMode writingMode) {
        if (writingMode == null) {
            throw new PosterException("writingMode can not be null");
        }
        this.writingMode = writingMode;
        return this;
    }

    /**
     * 设置竖排列方向
     *
     * @param columnDirection 列方向
     * @return 当前文本块样式
     */
    public TextBlockStyle setColumnDirection(ColumnDirection columnDirection) {
        if (columnDirection == null) {
            throw new PosterException("columnDirection can not be null");
        }
        this.columnDirection = columnDirection;
        return this;
    }

    /**
     * 设置竖排最大列高
     *
     * @param maxVerticalWidth 最大列高，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setMaxVerticalWidth(Integer maxVerticalWidth) {
        if (maxVerticalWidth != null && maxVerticalWidth <= 0) {
            throw new PosterException("maxVerticalWidth must be greater than 0");
        }
        this.maxVerticalWidth = maxVerticalWidth;
        return this;
    }

    /**
     * 设置竖排列内对齐方式
     *
     * @param verticalAlign 列内对齐方式
     * @return 当前文本块样式
     */
    public TextBlockStyle setVerticalAlign(VerticalAlign verticalAlign) {
        if (verticalAlign == null) {
            throw new PosterException("verticalAlign can not be null");
        }
        this.verticalAlign = verticalAlign;
        return this;
    }

    /**
     * 设置竖排列间距（列与列之间的左右留白）
     *
     * @param columnSpacing 列间距，单位为像素，必须大于等于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setColumnSpacing(Integer columnSpacing) {
        if (columnSpacing != null && columnSpacing < 0) {
            throw new PosterException("columnSpacing must be greater than or equal to 0");
        }
        this.columnSpacing = columnSpacing;
        return this;
    }

    /**
     * 设置自适应调整文本大小以适应指定宽度
     * 仅对单 TextSpan 的横排文本生效
     *
     * @param targetWidth 目标宽度，必须大于 0
     * @param minFontSize 最小字体大小，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setAutoFitText(int targetWidth, int minFontSize) {
        if (targetWidth <= 0) {
            throw new PosterException("targetWidth must be greater than 0");
        }
        if (minFontSize <= 0) {
            throw new PosterException("minFontSize must be greater than 0");
        }
        this.autoFitText = true;
        this.autoFitTargetWidth = targetWidth;
        this.autoFitTargetHeight = null;
        this.autoFitMinFontSize = minFontSize;
        return this;
    }

    /**
     * 设置按宽高自适应调整文本大小
     * 支持多行与多 TextSpan 等比缩放
     *
     * @param targetWidth  目标宽度，必须大于 0
     * @param targetHeight 目标高度，必须大于 0
     * @param minFontSize  最小字体大小，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setAutoFitText(int targetWidth, int targetHeight, int minFontSize) {
        if (targetWidth <= 0) {
            throw new PosterException("targetWidth must be greater than 0");
        }
        if (targetHeight <= 0) {
            throw new PosterException("targetHeight must be greater than 0");
        }
        if (minFontSize <= 0) {
            throw new PosterException("minFontSize must be greater than 0");
        }
        this.autoFitText = true;
        this.autoFitTargetWidth = targetWidth;
        this.autoFitTargetHeight = targetHeight;
        this.autoFitMinFontSize = minFontSize;
        return this;
    }

    /**
     * 设置文本框宽度
     *
     * @param width 文本框宽度，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setWidth(Integer width) {
        if (width == null || width <= 0) {
            throw new PosterException("width must be greater than 0");
        }
        this.width = width;
        return this;
    }

    /**
     * 设置文本框高度
     *
     * @param height 文本框高度，必须大于 0
     * @return 当前文本块样式
     */
    public TextBlockStyle setHeight(Integer height) {
        if (height == null || height <= 0) {
            throw new PosterException("height must be greater than 0");
        }
        this.height = height;
        return this;
    }

    /**
     * 设置文本描边
     *
     * @param stroke 文本描边
     * @return 当前文本块样式
     */
    public TextBlockStyle setStroke(TextStroke stroke) {
        if (stroke == null) {
            throw new PosterException("stroke can not be null");
        }
        this.stroke = stroke;
        return this;
    }

    /**
     * 设置文本断行策略
     *
     * @param lineBreakStrategy 文本断行策略
     * @return 当前文本块样式
     */
    public TextBlockStyle setLineBreakStrategy(LineBreakStrategy lineBreakStrategy) {
        if (lineBreakStrategy == null) {
            throw new PosterException("lineBreakStrategy can not be null");
        }
        this.lineBreakStrategy = lineBreakStrategy;
        return this;
    }

    /**
     * 复制当前样式，用于布局过程的无副作用快照
     *
     * @return 新的样式副本
     */
    public TextBlockStyle copy() {
        TextBlockStyle copy = new TextBlockStyle();
        if (getColor() != null) {
            copy.setColor(getColor());
        }
        if (getFontName() != null) {
            copy.setFontName(getFontName());
        }
        if (getFontStyle() != null) {
            copy.setFontStyle(getFontStyle());
        }
        if (getFontSize() != null) {
            copy.setFontSize(getFontSize());
        }
        copy.setUnderline(getUnderline());
        copy.setStrikeThrough(getStrikeThrough());
        copy.setLetterSpacing(getLetterSpacing());
        copy.setBackgroundColor(getBackgroundColor());
        copy.setBackgroundPadding(getBackgroundPadding());
        copy.setBackgroundRadius(getBackgroundRadius());
        copy.font = this.font;
        copy.baseLine = this.baseLine;
        copy.textAlign = this.textAlign;
        copy.maxTextWidth = this.maxTextWidth;
        copy.lineHeight = this.lineHeight;
        copy.maxLines = this.maxLines;
        copy.textOverflow = this.textOverflow;
        copy.writingMode = this.writingMode;
        copy.columnDirection = this.columnDirection;
        copy.columnSpacing = this.columnSpacing;
        copy.maxVerticalWidth = this.maxVerticalWidth;
        copy.verticalAlign = this.verticalAlign;
        copy.autoFitText = this.autoFitText;
        copy.autoFitTargetWidth = this.autoFitTargetWidth;
        copy.autoFitMinFontSize = this.autoFitMinFontSize;
        copy.autoFitTargetHeight = this.autoFitTargetHeight;
        copy.width = this.width;
        copy.height = this.height;
        copy.stroke = this.stroke;
        copy.lineBreakStrategy = this.lineBreakStrategy;
        return copy;
    }
}
