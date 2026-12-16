package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;

import java.util.ArrayList;
import java.util.List;

/**
 * Flex 布局纯计算引擎，不依赖图形上下文
 *
 * @author biaoy
 * @since 0.4.0
 */
public class FlexLayoutEngine {

    /**
     * 计算 Flex 布局
     *
     * @param items           子元素尺寸盒列表，使用其宽高作为测量尺寸
     * @param containerWidth  内容区宽度
     * @param containerHeight 内容区高度
     * @param direction       主轴方向
     * @param gap             主轴与交叉轴间距
     * @param justifyContent  主轴对齐方式
     * @param alignItems      交叉轴对齐方式
     * @param wrap            是否换行
     * @return 按输入顺序返回的局部布局盒列表
     */
    public List<LayoutBox> layout(List<LayoutBox> items, int containerWidth, int containerHeight,
                                  FlexDirection direction, int gap, JustifyContent justifyContent,
                                  ItemAlign alignItems, boolean wrap) {
        if (items == null) {
            throw new PosterException("flex items can not be null");
        }
        if (containerWidth < 0 || containerHeight < 0) {
            throw new PosterException("flex container size can not be negative");
        }
        if (gap < 0) {
            throw new PosterException("flex gap can not be negative");
        }
        FlexDirection actualDirection = direction == null ? FlexDirection.ROW : direction;
        JustifyContent actualJustify = justifyContent == null ? JustifyContent.START : justifyContent;
        ItemAlign actualAlign = alignItems == null ? ItemAlign.START : alignItems;
        boolean isRow = actualDirection == FlexDirection.ROW;
        int mainSize = isRow ? containerWidth : containerHeight;

        // 先按主轴尺寸切分轴线，后续对齐均以单条轴线为单位
        List<List<Integer>> lines = buildLines(items, mainSize, isRow, gap, wrap);
        List<LayoutBox> result = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            result.add(null);
        }

        int crossOffset = 0;
        for (List<Integer> line : lines) {
            int lineCross = 0;
            int usedMain = 0;
            // 统计单条轴线的主轴占用宽度与交叉轴最大尺寸
            for (int i = 0; i < line.size(); i++) {
                LayoutBox item = items.get(line.get(i));
                lineCross = Math.max(lineCross, isRow ? item.getHeight() : item.getWidth());
                usedMain += isRow ? item.getWidth() : item.getHeight();
                if (i > 0) {
                    usedMain += gap;
                }
            }
            int remaining = mainSize - usedMain;
            // 空间充足时按 justifyContent 分配留白与额外间距，溢出时统一靠起始端排列
            boolean distribute = remaining > 0;
            int leading = distribute ? actualJustify.leading(remaining, line.size()) : 0;
            int mainPos = leading;
            for (int i = 0; i < line.size(); i++) {
                int itemIndex = line.get(i);
                LayoutBox item = items.get(itemIndex);
                int itemMain = isRow ? item.getWidth() : item.getHeight();
                int itemCross = isRow ? item.getHeight() : item.getWidth();
                int crossPos = crossOffset + actualAlign.offset(lineCross, itemCross);
                LayoutBox box;
                if (isRow) {
                    box = LayoutBox.builder().x(mainPos).y(crossPos)
                            .width(item.getWidth()).height(item.getHeight()).build();
                } else {
                    box = LayoutBox.builder().x(crossPos).y(mainPos)
                            .width(item.getWidth()).height(item.getHeight()).build();
                }
                result.set(itemIndex, box);
                mainPos += itemMain;
                if (i < line.size() - 1) {
                    mainPos += gap;
                    if (distribute && remaining > 0) {
                        mainPos += actualJustify.gapExtra(remaining, i, line.size());
                    }
                }
            }
            // 当前轴线末尾额外追加 gap，为下一条轴线预留行间距
            crossOffset += lineCross + gap;
        }
        return result;
    }

    /**
     * 将子元素按主轴尺寸切分为多条主轴线
     *
     * @param items    子元素尺寸盒列表
     * @param mainSize 主轴可用尺寸
     * @param isRow    是否为水平主轴
     * @param gap      主轴间距
     * @param wrap     是否允许换行
     * @return 每条主轴线的元素下标列表
     */
    private List<List<Integer>> buildLines(List<LayoutBox> items, int mainSize, boolean isRow,
                                           int gap, boolean wrap) {
        List<List<Integer>> lines = new ArrayList<>();
        List<Integer> current = new ArrayList<>();
        int usedMain = 0;
        for (int i = 0; i < items.size(); i++) {
            LayoutBox item = items.get(i);
            int itemMain = isRow ? item.getWidth() : item.getHeight();
            if (wrap && !current.isEmpty() && usedMain + gap + itemMain > mainSize) {
                // 开启换行且当前轴放不下时，结束当前轴线并另起一行
                lines.add(current);
                current = new ArrayList<>();
                usedMain = 0;
            }
            if (!current.isEmpty()) {
                usedMain += gap;
            }
            current.add(i);
            usedMain += itemMain;
        }
        if (!current.isEmpty()) {
            lines.add(current);
        }
        return lines;
    }
}
