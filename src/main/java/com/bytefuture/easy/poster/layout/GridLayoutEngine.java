package com.bytefuture.easy.poster.layout;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.model.ItemAlign;

import java.util.ArrayList;
import java.util.List;

/**
 * Grid 布局纯计算引擎，不依赖图形上下文
 *
 * @author biaoy
 * @since 0.4.0
 */
public class GridLayoutEngine {

    /**
     * 计算 Grid 布局
     *
     * @param items            子元素尺寸盒列表，使用其宽高作为测量尺寸
     * @param containerWidth   内容区宽度
     * @param containerHeight  内容区高度
     * @param columns          列数，可为 null
     * @param rows             行数，可为 null
     * @param cellWidth        固定单元格宽度，可为 null
     * @param cellHeight       固定单元格高度，可为 null
     * @param gap              行列间距
     * @param horizontalAlign  单元格内水平对齐
     * @param verticalAlign    单元格内垂直对齐
     * @return 按输入顺序返回的局部布局盒列表
     */
    public List<LayoutBox> layout(List<LayoutBox> items, int containerWidth, int containerHeight,
                                  Integer columns, Integer rows, Integer cellWidth, Integer cellHeight,
                                  int gap, ItemAlign horizontalAlign, ItemAlign verticalAlign) {
        if (items == null) {
            throw new PosterException("grid items can not be null");
        }
        if (containerWidth < 0 || containerHeight < 0) {
            throw new PosterException("grid container size can not be negative");
        }
        if (gap < 0) {
            throw new PosterException("grid gap can not be negative");
        }
        boolean fixedCell = cellWidth != null || cellHeight != null;
        boolean gridMode = columns != null || rows != null;
        if (fixedCell && gridMode) {
            throw new PosterException("grid cellWidth/cellHeight can not be used with columns/rows");
        }
        if (!fixedCell && !gridMode) {
            throw new PosterException("grid must define columns/rows or cellWidth/cellHeight");
        }
        if (fixedCell && (cellWidth == null || cellHeight == null)) {
            throw new PosterException("grid cellWidth and cellHeight must be set together");
        }
        if (fixedCell && (cellWidth <= 0 || cellHeight <= 0)) {
            throw new PosterException("grid cell size must be greater than 0");
        }
        if (columns != null && columns <= 0) {
            throw new PosterException("grid columns must be greater than 0");
        }
        if (rows != null && rows <= 0) {
            throw new PosterException("grid rows must be greater than 0");
        }

        ItemAlign hAlign = horizontalAlign == null ? ItemAlign.START : horizontalAlign;
        ItemAlign vAlign = verticalAlign == null ? ItemAlign.START : verticalAlign;
        int count = items.size();
        if (count == 0) {
            return new ArrayList<>();
        }

        int columnCount;
        int rowCount;
        int resolvedCellWidth;
        int resolvedCellHeight;
        if (fixedCell) {
            // 固定单元格模式按容器宽度推导每行可容纳列数，至少保留 1 列避免除零
            columnCount = Math.max(1, (containerWidth + gap) / (cellWidth + gap));
            resolvedCellWidth = cellWidth;
            resolvedCellHeight = cellHeight;
            // 行数由元素数量向上取整得到
            rowCount = (count + columnCount - 1) / columnCount;
        } else if (columns != null && rows != null) {
            // 行列都显式指定时直接按可用区域均分
            columnCount = columns;
            rowCount = rows;
            resolvedCellWidth = cellWidth(containerWidth, columnCount, gap);
            resolvedCellHeight = cellHeight(containerHeight, rowCount, gap);
        } else if (columns != null) {
            // 仅指定列数时，行数按元素数量向上取整
            columnCount = columns;
            rowCount = (count + columnCount - 1) / columnCount;
            resolvedCellWidth = cellWidth(containerWidth, columnCount, gap);
            resolvedCellHeight = cellHeight(containerHeight, rowCount, gap);
        } else {
            // 仅指定行数时，列数按元素数量向上取整
            rowCount = rows;
            columnCount = (count + rowCount - 1) / rowCount;
            resolvedCellWidth = cellWidth(containerWidth, columnCount, gap);
            resolvedCellHeight = cellHeight(containerHeight, rowCount, gap);
        }

        List<LayoutBox> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            LayoutBox item = items.get(i);
            // 行优先依次填充单元格，再在单元格内按对齐方式偏移元素
            int row = i / columnCount;
            int col = i % columnCount;
            int cellX = col * (resolvedCellWidth + gap);
            int cellY = row * (resolvedCellHeight + gap);
            int x = cellX + hAlign.offset(resolvedCellWidth, item.getWidth());
            int y = cellY + vAlign.offset(resolvedCellHeight, item.getHeight());
            result.add(LayoutBox.builder()
                    .x(x).y(y)
                    .width(item.getWidth()).height(item.getHeight())
                    .build());
        }
        return result;
    }

    /**
     * 计算均分后的列宽或行高
     *
     * @param total  总可用尺寸
     * @param count  数量
     * @param gap    间距
     * @return 单元格尺寸，向下取整且不小于 0
     */
    private int cellWidth(int total, int count, int gap) {
        if (count <= 0) {
            return 0;
        }
        return Math.max(0, (total - gap * (count - 1)) / count);
    }

    /**
     * 计算均分后的行高
     *
     * @param total 总可用高度
     * @param count 行数
     * @param gap   间距
     * @return 单元格高度，向下取整且不小于 0
     */
    private int cellHeight(int total, int count, int gap) {
        if (count <= 0) {
            return 0;
        }
        return Math.max(0, (total - gap * (count - 1)) / count);
    }
}
