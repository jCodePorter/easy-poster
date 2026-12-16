package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.model.ItemAlign;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Grid 布局引擎功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class GridLayoutEngineTest {

    private final GridLayoutEngine engine = new GridLayoutEngine();

    private LayoutBox box(int width, int height) {
        return LayoutBox.builder().width(width).height(height).build();
    }

    @Test
    public void testColumnsOnlyModeAndCenterAlignment() {
        List<LayoutBox> items = Arrays.asList(box(40, 20), box(30, 20), box(50, 30));
        List<LayoutBox> result = engine.layout(items, 210, 210, 2, null, null, null,
                10, ItemAlign.CENTER, ItemAlign.CENTER);
        int cellW = (210 - 10) / 2;
        int cellH = (210 - 10) / 2;
        assertEquals((cellW - 40) / 2, result.get(0).getX());
        assertEquals((cellH - 20) / 2, result.get(0).getY());
        assertEquals(cellW + 10 + (cellW - 30) / 2, result.get(1).getX());
        assertEquals((cellH - 20) / 2, result.get(1).getY());
        assertEquals((cellW - 50) / 2, result.get(2).getX());
        assertEquals(cellH + 10 + (cellH - 30) / 2, result.get(2).getY());
    }

    @Test
    public void testRowsOnlyModeAndEndAlignment() {
        List<LayoutBox> items = Arrays.asList(box(20, 20), box(30, 40));
        List<LayoutBox> result = engine.layout(items, 200, 210, null, 3, null, null,
                10, ItemAlign.END, ItemAlign.END);
        int cellH = (210 - 20) / 3;
        int cellW = 200;
        assertEquals(cellW - 20, result.get(0).getX());
        assertEquals(cellH - 20, result.get(0).getY());        assertEquals(cellW - 30, result.get(1).getX());
        assertEquals(cellH + 10 + cellH - 40, result.get(1).getY());
    }

    @Test
    public void testColumnsAndRowsBothSet() {
        List<LayoutBox> items = Arrays.asList(box(10, 10), box(10, 10), box(10, 10), box(10, 10));
        List<LayoutBox> result = engine.layout(items, 110, 110, 2, 2, null, null,
                10, ItemAlign.START, ItemAlign.START);
        assertEquals(0, result.get(0).getX());
        assertEquals(60, result.get(1).getX());
        assertEquals(0, result.get(2).getX());
        assertEquals(60, result.get(2).getY());
        assertEquals(60, result.get(3).getX());
    }

    @Test
    public void testFixedCellModeAndOverflow() {
        List<LayoutBox> items = Arrays.asList(box(20, 20), box(20, 20), box(20, 20), box(20, 20));
        List<LayoutBox> result = engine.layout(items, 210, 100, null, null, 50, 40,
                10, ItemAlign.CENTER, ItemAlign.CENTER);
        assertEquals(15, result.get(0).getX());
        assertEquals(10, result.get(0).getY());
        assertEquals(75, result.get(1).getX());
        assertEquals(135, result.get(2).getX());
        assertEquals(15, result.get(3).getX());
        assertEquals(60, result.get(3).getY());
    }

    @Test
    public void testInvalidGridConfiguration() {
        try {
            engine.layout(Arrays.asList(box(10, 10)), 100, 100, null, null,
                    null, null, 0, ItemAlign.START, ItemAlign.START);
            fail("expected exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("columns"));
        }
        try {
            engine.layout(Arrays.asList(box(10, 10)), 100, 100, 2, null,
                    20, null, 0, ItemAlign.START, ItemAlign.START);
            fail("expected exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("cellWidth"));
        }
        try {
            engine.layout(Arrays.asList(box(10, 10)), 100, 100, 2, 2,
                    20, 20, 0, ItemAlign.START, ItemAlign.START);
            fail("expected exception");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("can not be used"));
        }
    }
}
