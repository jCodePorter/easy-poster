package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.basic.RectangleElement;
import com.bytefuture.easy.poster.element.basic.TextElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.AbsolutePosition;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Position;
import com.bytefuture.easy.poster.geometry.RelativePosition;
import com.bytefuture.easy.poster.model.Config;
import com.bytefuture.easy.poster.model.PosterContext;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 布局测量上下文功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class LayoutContextTest {

    @Test
    public void testMeasureResetsPointAndKeepsPosition() {
        RectangleElement rect = new RectangleElement(100, 50);
        Position position = AbsolutePosition.of(Point.of(30, 40), Direction.TOP_LEFT);
        rect.setPosition(position);
        PosterContext posterContext = newPosterContext();
        try {
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(300, 200));
            Dimension dimension = context.measure(rect);

            assertEquals(100, dimension.getWidth());
            assertEquals(50, dimension.getHeight());
            assertEquals(0, dimension.getPoint().getX());
            assertEquals(0, dimension.getPoint().getY());
            assertSame(position, rect.getPosition());
            assertEquals(30, ((AbsolutePosition) rect.getPosition()).getPoint().getX());
            assertEquals(40, ((AbsolutePosition) rect.getPosition()).getPoint().getY());
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testDimensionElementUsesConstraintsWhenSizeZero() {
        RectangleElement rect = new RectangleElement(0, 0);
        PosterContext posterContext = newPosterContext();
        try {
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(240, 120));
            Dimension dimension = context.measure(rect);

            assertEquals(240, dimension.getWidth());
            assertEquals(120, dimension.getHeight());
            assertEquals(0, dimension.getPoint().getX());
            assertEquals(0, dimension.getPoint().getY());
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testRotateBoundsMeasured() {
        RectangleElement rect = new RectangleElement(100, 40);
        rect.setRotate(90);
        PosterContext posterContext = newPosterContext();
        try {
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(300, 200));
            Dimension dimension = context.measure(rect);

            assertEquals(100, dimension.getWidth());
            assertEquals(40, dimension.getHeight());
            assertEquals(40, dimension.getRotateWidth());
            assertEquals(100, dimension.getRotateHeight());
            assertEquals(0, dimension.getPoint().getX());
            assertEquals(0, dimension.getPoint().getY());
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testTextMeasureLocalAndPositionUnchanged() {
        TextElement text = new TextElement("hello layout");
        text.setFontSize(24);
        Position position = AbsolutePosition.of(Point.of(50, 60), Direction.TOP_LEFT);
        text.setPosition(position);
        PosterContext posterContext = newPosterContext();
        try {
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(300, 200));
            Dimension dimension = context.measure(text);

            assertTrue(dimension.getWidth() > 0);
            assertTrue(dimension.getHeight() > 0);
            assertEquals(0, dimension.getPoint().getX());
            assertEquals(0, dimension.getPoint().getY());
            assertSame(position, text.getPosition());
            assertEquals(50, ((AbsolutePosition) text.getPosition()).getPoint().getX());
            assertEquals(60, ((AbsolutePosition) text.getPosition()).getPoint().getY());
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testResolvePositionUsesContentAreaWithoutMutation() {
        RectangleElement rect = new RectangleElement(100, 50);
        Position relative = RelativePosition.of(Direction.BOTTOM_CENTER, Margin.of().setMarginBottom(20));
        rect.setPosition(relative);
        PosterContext posterContext = newPosterContext();
        try {
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(300, 200));
            Point point = context.resolvePosition(rect, 300, 200, 100, 50);

            assertEquals(100, point.getX());
            assertEquals(130, point.getY());
            assertSame(relative, rect.getPosition());
            assertEquals(20, ((RelativePosition) rect.getPosition()).getMargin().getMarginBottom());

            rect.setPosition((Position) null);
            Point origin = context.resolvePosition(rect, 300, 200, 100, 50);
            assertEquals(0, origin.getX());
            assertEquals(0, origin.getY());

            rect.setPosition(LocalAbsolutePosition.of(Point.of(15, 25)));
            Point local = context.resolvePosition(rect, 300, 200, 100, 50);
            assertEquals(15, local.getX());
            assertEquals(25, local.getY());
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testDefaultMeasureUsesCalculateDimensionWithoutChangingOriginConstant() {
        PosterContext posterContext = newPosterContext();
        try {
            AbstractElement<?> element = new RectangleElement(10, 10);
            element.setPosition(AbsolutePosition.of(Point.of(5, 5)));
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(50, 60));
            Dimension dimension = context.measure(element);
            assertEquals(10, dimension.getWidth());
            assertEquals(10, dimension.getHeight());
            assertEquals(0, dimension.getPoint().getX());
            assertEquals(0, dimension.getPoint().getY());
            assertEquals(0, Point.ORIGIN_COORDINATE.getX());
            assertEquals(0, Point.ORIGIN_COORDINATE.getY());
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testNestedDepthLimit() {
        PosterContext posterContext = newPosterContext();
        try {
            LayoutContext context = new LayoutContext(posterContext, LayoutConstraints.of(100, 100));
            for (int i = 0; i < 32; i++) {
                context = context.nested(100, 100);
            }
            assertEquals(32, context.getDepth());
            try {
                context.nested(100, 100);
                fail("expected PosterException");
            } catch (PosterException e) {
                assertTrue(e.getMessage().contains("depth"));
            }
        } finally {
            posterContext.getGraphics().dispose();
        }
    }

    @Test
    public void testNegativeConstraints() {
        try {
            LayoutConstraints.of(-1, 10);
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("negative"));
        }
    }

    private PosterContext newPosterContext() {
        BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        PosterContext context = new PosterContext();
        context.setConfig(new Config());
        context.setGraphics(graphics);
        return context;
    }
}
