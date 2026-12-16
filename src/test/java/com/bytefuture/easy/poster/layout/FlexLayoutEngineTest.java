package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Flex 布局引擎功能测试
 *
 * @author biaoy
 * @since 0.4.0
 */
public class FlexLayoutEngineTest {

    private final FlexLayoutEngine engine = new FlexLayoutEngine();

    private LayoutBox box(int width, int height) {
        return LayoutBox.builder().width(width).height(height).build();
    }

    @Test
    public void testRowStartWithGap() {
        List<LayoutBox> result = engine.layout(
                Arrays.asList(box(50, 20), box(30, 40)),
                300, 100, FlexDirection.ROW, 10,
                JustifyContent.START, ItemAlign.START, false);
        assertEquals(0, result.get(0).getX());
        assertEquals(0, result.get(0).getY());
        assertEquals(60, result.get(1).getX());
        assertEquals(0, result.get(1).getY());
        assertEquals(30, result.get(1).getWidth());
        assertEquals(40, result.get(1).getHeight());
    }

    @Test
    public void testColumnCenter() {
        List<LayoutBox> result = engine.layout(
                Arrays.asList(box(40, 20), box(20, 30)),
                100, 200, FlexDirection.COLUMN, 10,
                JustifyContent.CENTER, ItemAlign.CENTER, false);
        int used = 20 + 10 + 30;
        int leading = (200 - used) / 2;
        assertEquals(leading, result.get(0).getY());
        assertEquals(0, result.get(0).getX());
        assertEquals(leading + 30, result.get(1).getY());
        assertEquals((40 - 20) / 2, result.get(1).getX());
    }

    @Test
    public void testJustifyValuesWithRemainingSpace() {
        List<LayoutBox> items = Arrays.asList(box(30, 20), box(30, 20));
        assertEquals(0, engine.layout(items, 110, 50, FlexDirection.ROW, 0,
                JustifyContent.START, ItemAlign.START, false).get(0).getX());

        LayoutBox center = engine.layout(items, 110, 50, FlexDirection.ROW, 0,
                JustifyContent.CENTER, ItemAlign.START, false).get(0);
        assertEquals(25, center.getX());

        LayoutBox end = engine.layout(items, 110, 50, FlexDirection.ROW, 0,
                JustifyContent.END, ItemAlign.START, false).get(0);
        assertEquals(50, end.getX());

        List<LayoutBox> between = engine.layout(items, 110, 50, FlexDirection.ROW, 0,
                JustifyContent.SPACE_BETWEEN, ItemAlign.START, false);
        assertEquals(0, between.get(0).getX());
        assertEquals(80, between.get(1).getX());

        List<LayoutBox> around = engine.layout(items, 110, 50, FlexDirection.ROW, 0,
                JustifyContent.SPACE_AROUND, ItemAlign.START, false);
        assertEquals(13, around.get(0).getX());
        assertEquals(68, around.get(1).getX());

        List<LayoutBox> evenly = engine.layout(items, 110, 50, FlexDirection.ROW, 0,
                JustifyContent.SPACE_EVENLY, ItemAlign.START, false);
        assertEquals(17, evenly.get(0).getX());
        assertEquals(64, evenly.get(1).getX());
    }

    @Test
    public void testJustifySingleItemAndNoRemainingSpace() {
        List<LayoutBox> single = Arrays.asList(box(30, 20));
        assertEquals(0, engine.layout(single, 100, 50, FlexDirection.ROW, 0,
                JustifyContent.SPACE_BETWEEN, ItemAlign.START, false).get(0).getX());
        assertEquals(35, engine.layout(single, 100, 50, FlexDirection.ROW, 0,
                JustifyContent.SPACE_AROUND, ItemAlign.START, false).get(0).getX());
        assertEquals(35, engine.layout(single, 100, 50, FlexDirection.ROW, 0,
                JustifyContent.SPACE_EVENLY, ItemAlign.START, false).get(0).getX());

        List<LayoutBox> overflow = Arrays.asList(box(80, 20), box(80, 20));
        List<LayoutBox> result = engine.layout(overflow, 100, 50, FlexDirection.ROW, 10,
                JustifyContent.CENTER, ItemAlign.START, false);
        assertEquals(0, result.get(0).getX());
        assertEquals(90, result.get(1).getX());
    }

    @Test
    public void testAlignItemsEndAndCenter() {
        List<LayoutBox> items = Arrays.asList(box(30, 20), box(30, 40));
        List<LayoutBox> end = engine.layout(items, 100, 100, FlexDirection.ROW, 0,
                JustifyContent.START, ItemAlign.END, false);
        assertEquals(20, end.get(0).getY());
        assertEquals(20, end.get(0).getHeight());
        assertEquals(0, end.get(1).getY());

        List<LayoutBox> center = engine.layout(items, 100, 100, FlexDirection.ROW, 0,
                JustifyContent.START, ItemAlign.CENTER, false);
        assertEquals(10, center.get(0).getY());
    }

    @Test
    public void testWrapLinesAndRowSpacing() {
        List<LayoutBox> items = Arrays.asList(box(60, 20), box(60, 30), box(40, 10));
        List<LayoutBox> result = engine.layout(items, 100, 200, FlexDirection.ROW, 10,
                JustifyContent.START, ItemAlign.START, true);
        assertEquals(0, result.get(0).getX());
        assertEquals(0, result.get(0).getY());
        assertEquals(0, result.get(1).getX());
        assertEquals(30, result.get(1).getY());
        assertEquals(0, result.get(2).getX());
        assertEquals(70, result.get(2).getY());
    }

    @Test
    public void testWrapColumn() {
        List<LayoutBox> items = Arrays.asList(box(20, 60), box(30, 60), box(10, 30));
        List<LayoutBox> result = engine.layout(items, 200, 100, FlexDirection.COLUMN, 10,
                JustifyContent.START, ItemAlign.START, true);
        assertEquals(0, result.get(0).getX());
        assertEquals(0, result.get(0).getY());
        assertEquals(30, result.get(1).getX());
        assertEquals(0, result.get(1).getY());
        assertEquals(30, result.get(2).getX());
        assertEquals(70, result.get(2).getY());
    }
}
