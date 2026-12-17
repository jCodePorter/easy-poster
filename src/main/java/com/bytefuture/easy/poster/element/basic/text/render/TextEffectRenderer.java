package com.bytefuture.easy.poster.element.basic.text.render;

import com.bytefuture.easy.poster.element.basic.text.layout.CharCell;
import com.bytefuture.easy.poster.element.basic.text.layout.TextColumn;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLayoutResult;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLine;
import com.bytefuture.easy.poster.element.basic.text.layout.VerticalTextLayoutResult;
import com.bytefuture.easy.poster.element.basic.text.style.ResolvedTextStyle;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.ColumnDirection;
import com.bytefuture.easy.poster.model.Gradient;
import com.bytefuture.easy.poster.model.Shadow;
import com.bytefuture.easy.poster.model.TextStroke;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.LineMetrics;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 文本阴影与描边效果渲染器
 * 通过离屏 ARGB 图层合成阴影、描边、填充与装饰线
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextEffectRenderer {

    /**
     * 离屏图层创建计数，用于验证无特效路径不创建离屏图层
     */
    static final AtomicLong OFFSCREEN_LAYER_COUNT = new AtomicLong();

    /**
     * 字形轮廓计算使用的字体渲染上下文
     */
    private static final FontRenderContext GLYPH_FONT_RENDER_CONTEXT =
            new FontRenderContext(null, true, true);

    /**
     * 绘制横排文本阴影与描边效果
     *
     * @param graphics 目标图形上下文（已应用旋转与裁剪）
     * @param dimension 元素尺寸
     * @param layout 横排布局结果
     * @param gradient 文本块级渐变
     * @param shadow 阴影
     * @param stroke 文本描边
     */
    public void renderHorizontal(Graphics2D graphics, Dimension dimension, TextLayoutResult layout,
                                 Gradient gradient, Shadow shadow, TextStroke stroke) {
        List<StyledShape> glyphShapes = new ArrayList<>();
        List<StyledShape> decorationShapes = new ArrayList<>();
        Point point = dimension.getPoint();
        int lineHeight = layout.getLineHeight();
        for (int i = 0; i < layout.getLines().size(); i++) {
            TextLine line = layout.getLines().get(i);
            int baselineY = point.getY() + dimension.getYOffset() + i * lineHeight;
            int lineStartX = point.getX() + line.getOffsetX();
            for (TextLine.Segment segment : line.getSegments()) {
                collectRunShapes(graphics, segment.getText(), lineStartX + segment.getOffsetX(),
                        baselineY, segment.getStyle(), segment.getLetterSpacing(), glyphShapes, decorationShapes);
            }
        }
        compose(graphics, dimension, glyphShapes, decorationShapes, gradient, shadow, stroke);
    }

    /**
     * 绘制竖排文本阴影与描边效果
     *
     * @param graphics 目标图形上下文（已应用旋转与裁剪）
     * @param dimension 元素尺寸
     * @param layout 竖排布局结果
     * @param gradient 文本块级渐变
     * @param shadow 阴影
     * @param stroke 文本描边
     * @param columnDirection 列方向
     */
    public void renderVertical(Graphics2D graphics, Dimension dimension, VerticalTextLayoutResult layout,
                               Gradient gradient, Shadow shadow, TextStroke stroke, ColumnDirection columnDirection) {
        List<StyledShape> glyphShapes = new ArrayList<>();
        List<StyledShape> decorationShapes = new ArrayList<>();
        int startX = dimension.getPoint().getX();
        int startY = dimension.getPoint().getY() + dimension.getYOffset();
        int lineHeight = layout.getLineHeight();
        int columnStep = lineHeight + layout.getColumnSpacing();
        for (int i = 0; i < layout.getColumns().size(); i++) {
            TextColumn column = layout.getColumns().get(i);
            int columnX;
            if (columnDirection == ColumnDirection.RIGHT_TO_LEFT) {
                columnX = startX + layout.getWidth() - lineHeight - i * columnStep;
            } else {
                columnX = startX + i * columnStep;
            }
            for (CharCell cell : column.getCharacters()) {
                int drawX = columnX + (lineHeight - cell.getWidth()) / 2;
                int drawY = startY + cell.getOffsetY();
                collectRunShapes(graphics, cell.getCharacter(), drawX, drawY,
                        cell.getStyle(), 0, glyphShapes, decorationShapes);
            }
        }
        compose(graphics, dimension, glyphShapes, decorationShapes, gradient, shadow, stroke);
    }

    /**
     * 收集文本运行单元对应的字形轮廓与装饰线形状
     */
    private void collectRunShapes(Graphics2D graphics, String text, int x, int baselineY,
                                  ResolvedTextStyle style, int letterSpacing,
                                  List<StyledShape> glyphShapes, List<StyledShape> decorationShapes) {
        if (text.isEmpty()) {
            return;
        }
        Font font = style.getFont();
        FontMetrics fontMetrics = graphics.getFontMetrics(font);
        int codePointCount = text.codePointCount(0, text.length());
        if (letterSpacing <= 0 || codePointCount <= 1) {
            addGlyphAndDecorations(text, x, baselineY, style, font, fontMetrics, glyphShapes, decorationShapes);
            return;
        }
        int currentX = x;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            String ch = new String(Character.toChars(codePoint));
            addGlyphAndDecorations(ch, currentX, baselineY, style, font, fontMetrics, glyphShapes, decorationShapes);
            currentX += fontMetrics.stringWidth(ch) + letterSpacing;
            i += Character.charCount(codePoint);
        }
    }

    /**
     * 添加单个文本片段轮廓与装饰线
     */
    private void addGlyphAndDecorations(String text, int x, int baselineY, ResolvedTextStyle style,
                                        Font font, FontMetrics fontMetrics,
                                        List<StyledShape> glyphShapes, List<StyledShape> decorationShapes) {
        addShape(glyphShapes, createGlyphOutline(font, text, x, baselineY), style);
        int width = fontMetrics.stringWidth(text);
        if (width <= 0) {
            return;
        }
        LineMetrics lineMetrics = font.getLineMetrics(text, GLYPH_FONT_RENDER_CONTEXT);
        int thickness = Math.max(1, Math.round(lineMetrics.getUnderlineThickness()));
        if (style.isUnderline()) {
            int underlineY = baselineY + Math.round(lineMetrics.getUnderlineOffset());
            addShape(decorationShapes, new Rectangle2D.Double(x, underlineY, width, thickness), style);
        }
        if (style.isStrikeThrough()) {
            double strikeY = baselineY - lineMetrics.getAscent() / 3.0 - thickness / 2.0;
            addShape(decorationShapes, new Rectangle2D.Double(x, strikeY, width, thickness), style);
        }
    }

    /**
     * 创建文本字形轮廓
     */
    private Shape createGlyphOutline(Font font, String text, int x, int baselineY) {
        GlyphVector glyphVector = font.createGlyphVector(GLYPH_FONT_RENDER_CONTEXT, text);
        return glyphVector.getOutline(x, baselineY);
    }

    /**
     * 添加非空形状
     */
    private void addShape(List<StyledShape> shapes, Shape shape, ResolvedTextStyle style) {
        if (shape == null) {
            return;
        }
        Rectangle2D bounds = shape.getBounds2D();
        if (bounds.getWidth() <= 0 || bounds.getHeight() <= 0) {
            return;
        }
        shapes.add(new StyledShape(shape, style));
    }

    /**
     * 将形状列表合成到目标上下文
     */
    private void compose(Graphics2D graphics, Dimension dimension,
                         List<StyledShape> glyphShapes, List<StyledShape> decorationShapes,
                         Gradient gradient, Shadow shadow, TextStroke stroke) {
        if (glyphShapes.isEmpty() && decorationShapes.isEmpty()) {
            return;
        }
        if (shadow == null && stroke == null) {
            return;
        }

        List<StyledShape> allShapes = new ArrayList<>(glyphShapes.size() + decorationShapes.size());
        allShapes.addAll(glyphShapes);
        allShapes.addAll(decorationShapes);
        Rectangle2D contentBounds = calculateContentBounds(allShapes);

        double strokePadding = stroke == null ? 0 : Math.ceil((stroke.getWidth() + 1) / 2.0);
        double shadowPadding = 0;
        if (shadow != null) {
            shadowPadding = Math.max(Math.max(shadow.getBlurRadius() * 2.0, Math.abs(shadow.getOffsetX())),
                    Math.abs(shadow.getOffsetY()));
        }
        double padding = strokePadding + shadowPadding + 2;
        int originX = (int) Math.floor(contentBounds.getMinX() - padding);
        int originY = (int) Math.floor(contentBounds.getMinY() - padding);
        int layerWidth = (int) Math.ceil(contentBounds.getMaxX() + padding) - originX;
        int layerHeight = (int) Math.ceil(contentBounds.getMaxY() + padding) - originY;
        if (layerWidth <= 0 || layerHeight <= 0) {
            return;
        }

        Paint originalPaint = graphics.getPaint();
        Color originalColor = graphics.getColor();
        Font originalFont = graphics.getFont();
        Stroke originalStroke = graphics.getStroke();

        BufferedImage layer = new BufferedImage(layerWidth, layerHeight, BufferedImage.TYPE_INT_ARGB);
        OFFSCREEN_LAYER_COUNT.incrementAndGet();
        Graphics2D layerGraphics = layer.createGraphics();
        applyQualityHints(layerGraphics);
        layerGraphics.translate(-originX, -originY);

        // 1. 阴影层：先绘制字形与描边合并轮廓，模糊后按偏移平移合成
        if (shadow != null) {
            drawShadow(layerGraphics, layerWidth, layerHeight, originX, originY,
                    allShapes, shadow, stroke);
        }

        // 2. 描边
        if (stroke != null) {
            layerGraphics.setPaint(stroke.getColor());
            layerGraphics.setStroke(new BasicStroke(stroke.getWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (StyledShape shape : allShapes) {
                layerGraphics.draw(shape.shape);
            }
        }

        // 3. 填充字形
        layerGraphics.setStroke(new BasicStroke(1f));
        Paint gradientPaint = gradient == null ? null : gradient.toGradient(dimension);
        fillShapes(layerGraphics, glyphShapes, gradientPaint);

        // 4. 填充装饰线
        fillShapes(layerGraphics, decorationShapes, gradientPaint);

        layerGraphics.dispose();

        graphics.drawImage(layer, originX, originY, null);

        graphics.setStroke(originalStroke);
        graphics.setFont(originalFont);
        graphics.setPaint(originalPaint);
        graphics.setColor(originalColor);
    }

    /**
     * 绘制阴影层并合成到目标图层
     */
    private void drawShadow(Graphics2D layerGraphics, int layerWidth, int layerHeight,
                            int originX, int originY, List<StyledShape> allShapes,
                            Shadow shadow, TextStroke stroke) {
        BufferedImage shadowImage = new BufferedImage(layerWidth, layerHeight, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D shadowGraphics = shadowImage.createGraphics();
        applyQualityHints(shadowGraphics);
        shadowGraphics.translate(-originX, -originY);
        shadowGraphics.setComposite(AlphaComposite.Src);
        shadowGraphics.setPaint(shadow.getColor());
        shadowGraphics.setStroke(stroke == null ? new BasicStroke(1f)
                : new BasicStroke(stroke.getWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (StyledShape shape : allShapes) {
            shadowGraphics.fill(shape.shape);
        }
        if (stroke != null) {
            for (StyledShape shape : allShapes) {
                shadowGraphics.draw(shape.shape);
            }
        }
        shadowGraphics.dispose();

        if (shadow.getBlurRadius() > 0) {
            float[] matrix = buildBlurMatrix(shadow.getBlurRadius());
            ConvolveOp horizontal = new ConvolveOp(new Kernel(matrix.length, 1, matrix),
                    ConvolveOp.EDGE_NO_OP, null);
            ConvolveOp vertical = new ConvolveOp(new Kernel(1, matrix.length, matrix),
                    ConvolveOp.EDGE_NO_OP, null);
            shadowImage = vertical.filter(horizontal.filter(shadowImage, null), null);
        }
        layerGraphics.drawImage(shadowImage, originX + shadow.getOffsetX(), originY + shadow.getOffsetY(), null);
    }

    /**
     * 按样式填充形状列表
     */
    private void fillShapes(Graphics2D layerGraphics, List<StyledShape> shapes, Paint gradientPaint) {
        for (StyledShape shape : shapes) {
            if (gradientPaint != null && !shape.style.isSpanColorOverride()) {
                layerGraphics.setPaint(gradientPaint);
            } else {
                layerGraphics.setPaint(shape.style.getColor());
            }
            layerGraphics.fill(shape.shape);
        }
    }

    /**
     * 计算形状列表的内容包围盒
     */
    private Rectangle2D calculateContentBounds(List<StyledShape> shapes) {
        Rectangle2D bounds = null;
        for (StyledShape shape : shapes) {
            Rectangle2D shapeBounds = shape.shape.getBounds2D();
            if (bounds == null) {
                bounds = (Rectangle2D) shapeBounds.clone();
            } else {
                Rectangle2D.union(bounds, shapeBounds, bounds);
            }
        }
        return bounds;
    }

    /**
     * 设置离屏图层抗锯齿绘制提示
     */
    private void applyQualityHints(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /**
     * 构建与 Shadow 一致的一维高斯模糊核
     */
    private float[] buildBlurMatrix(int radius) {
        int size = radius * 2 + 1;
        float[] matrix = new float[size];
        float sigma = radius / 3.0f;
        float sum = 0;
        for (int i = 0; i < size; i++) {
            float x = i - radius;
            matrix[i] = (float) Math.exp(-(x * x) / (2 * sigma * sigma));
            sum += matrix[i];
        }
        for (int i = 0; i < size; i++) {
            matrix[i] /= sum;
        }
        return matrix;
    }

    /**
     * 获取离屏图层创建次数
     */
    static long getOffscreenLayerCount() {
        return OFFSCREEN_LAYER_COUNT.get();
    }

    /**
     * 重置离屏图层创建次数
     */
    static void resetOffscreenLayerCount() {
        OFFSCREEN_LAYER_COUNT.set(0);
    }

    /**
     * 带样式的形状
     */
    private static final class StyledShape {
        private final Shape shape;
        private final ResolvedTextStyle style;

        private StyledShape(Shape shape, ResolvedTextStyle style) {
            this.shape = shape;
            this.style = style;
        }
    }
}
