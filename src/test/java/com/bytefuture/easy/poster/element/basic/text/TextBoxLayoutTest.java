package com.bytefuture.easy.poster.element.basic.text;

import com.bytefuture.easy.poster.EasyPoster;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.element.basic.text.layout.TextLayoutResult;
import com.bytefuture.easy.poster.element.basic.text.pipeline.TextPipeline;
import com.bytefuture.easy.poster.element.basic.text.style.TextOverflow;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.layout.LayoutConstraints;
import com.bytefuture.easy.poster.layout.LayoutContext;
import com.bytefuture.easy.poster.model.PosterContext;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 文本框布局功能测试
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextBoxLayoutTest {

    @Test
    public void testWidthAndHeightValidation() {
        assertPosterException(() -> new TextElement("a").setWidth(0));
        assertPosterException(() -> new TextElement("a").setWidth(-1));
        assertPosterException(() -> new TextElement("a").setHeight(0));
        assertPosterException(() -> new TextElement("a").setHeight(-1));
        assertPosterException(() -> new TextElement("a").setAutoFitText(100, 0, 10));
        assertPosterException(() -> new TextElement("a").setAutoFitText(100, 100, 0));
    }

    @Test
    public void testBoxLayoutDimsAndPosition() {
        TextElement element = new TextElement("A")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(200)
                .setHeight(120)
                .setPosition(RelativePosition.of(Direction.CENTER));

        TextLayoutResult result = layout(element, 400, 300);

        assertEquals(200, result.getWidth());
        assertEquals(120, result.getHeight());
        assertEquals(30, result.getContentHeight());
        assertEquals(0, result.getVerticalOffset());
        assertEquals(20, result.getAppliedFontSize());
        assertFalse(result.isOverflowed());
        assertEquals(100, result.getPoint().getX());
        assertEquals(90, result.getPoint().getY());
    }

    @Test
    public void testWidthWithMaxTextWidthWrapsAtSmallerWidth() {
        TextElement element = new TextElement("这是一段用于验证换行宽度上限的较长文本内容")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(28)
                .setWidth(180)
                .setMaxTextWidth(80)
                .setPosition(AbsolutePosition.of(Point.of(10, 20)));

        TextLayoutResult result = layout(element, 500, 500);

        assertEquals(180, result.getWidth());
        assertTrue(result.getLines().size() > 1);
        for (com.bytefuture.easy.poster.element.basic.text.layout.TextLine line : result.getLines()) {
            assertTrue("line width should honor maxTextWidth", line.getWidth() <= 80);
        }
    }

    @Test
    public void testHeightOnlyBoxKeepsContentHeight() {
        TextElement element = new TextElement("A")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setHeight(90)
                .setPosition(AbsolutePosition.of(Point.of(10, 20)));

        TextLayoutResult result = layout(element, 300, 300);

        assertEquals(90, result.getHeight());
        assertEquals(30, result.getContentHeight());
        assertEquals(0, result.getVerticalOffset());
    }

    @Test
    public void testMeasurePrefersBoxDimensions() {
        EasyPoster poster = new EasyPoster(300, 300);
        TextElement element = new TextElement("测量")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setWidth(220)
                .setHeight(90);
        PosterContext context = context(poster, 300, 300);
        LayoutContext layoutContext = new LayoutContext(context, LayoutConstraints.of(100, 40));

        com.bytefuture.easy.poster.geometry.Dimension dimension = layoutContext.measure(element);

        assertEquals(220, dimension.getWidth());
        assertEquals(90, dimension.getHeight());
        assertEquals(0, dimension.getPoint().getX());
        assertEquals(0, dimension.getPoint().getY());
    }

    @Test
    public void testLegacyNoBoxUnchanged() {
        TextElement element = new TextElement("旧路径")
                .setFont(new Font(Font.DIALOG, Font.PLAIN, 20))
                .setLineHeight(30)
                .setTextOverflow(TextOverflow.CLIP)
                .setPosition(AbsolutePosition.of(Point.of(10, 20)));

        TextLayoutResult result = layout(element, 300, 300);

        assertEquals(30, result.getHeight());
        assertEquals(30, result.getContentHeight());
        assertEquals(0, result.getVerticalOffset());
        assertEquals(0, result.getYOffset());
        assertEquals(20, result.getAppliedFontSize());
        assertFalse(result.isOverflowed());
    }

    static TextLayoutResult layout(TextElement element, int posterWidth, int posterHeight) {
        EasyPoster poster = new EasyPoster(posterWidth, posterHeight);
        PosterContext context = context(poster, posterWidth, posterHeight);
        Object layout = new TextPipeline().resolveLayout(element, element.getPosition(), context,
                posterWidth, posterHeight);
        Graphics2D graphics = context.getGraphics();
        graphics.dispose();
        return (TextLayoutResult) layout;
    }

    static PosterContext context(EasyPoster poster, int posterWidth, int posterHeight) {
        BufferedImage image = new BufferedImage(posterWidth, posterHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        PosterContext context = new PosterContext();
        context.setEasyPoster(poster);
        context.setGraphics(graphics);
        context.setConfig(poster.getConfig());
        return context;
    }

    private void assertPosterException(Runnable runnable) {
        try {
            runnable.run();
            fail("expected PosterException");
        } catch (PosterException expected) {
            // expected
        }
    }
}
