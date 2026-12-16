package com.bytefuture.easy.poster.element.advance;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.layout.GridLayoutEngine;
import com.bytefuture.easy.poster.layout.LayoutBox;
import com.bytefuture.easy.poster.layout.LayoutContext;
import com.bytefuture.easy.poster.model.ItemAlign;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 网格布局容器
 *
 * @author biaoy
 * @since 0.4.0
 */
public class GridContainer extends ContainerElement<GridContainer> {

    /**
     * 列数
     */
    private Integer columns;

    /**
     * 行数
     */
    private Integer rows;

    /**
     * 固定单元格宽度
     */
    private Integer cellWidth;

    /**
     * 固定单元格高度
     */
    private Integer cellHeight;

    /**
     * 行列间距
     */
    private int gap = 0;

    /**
     * 单元格内水平对齐方式
     */
    private ItemAlign horizontalAlign = ItemAlign.START;

    /**
     * 单元格内垂直对齐方式
     */
    private ItemAlign verticalAlign = ItemAlign.START;

    /**
     * Grid 布局计算引擎
     */
    private final transient GridLayoutEngine layoutEngine = new GridLayoutEngine();

    /**
     * 使用固定宽高创建 Grid 容器
     *
     * @param width  容器宽度
     * @param height 容器高度
     */
    public GridContainer(int width, int height) {
        super(width, height);
    }

    /**
     * 创建固定宽高的 Grid 容器
     *
     * @param width  容器宽度
     * @param height 容器高度
     * @return Grid 容器
     */
    public static GridContainer of(int width, int height) {
        return new GridContainer(width, height);
    }

    /**
     * 设置列数
     *
     * @param columns 列数
     * @return 当前容器
     */
    public GridContainer setColumns(Integer columns) {
        if (columns == null) {
            throw new PosterException("grid columns can not be null");
        }
        if (columns <= 0) {
            throw new PosterException("grid columns must be greater than 0");
        }
        if (cellWidth != null || cellHeight != null) {
            throw new PosterException("grid columns/rows can not be used with cellWidth/cellHeight");
        }
        this.columns = columns;
        return this;
    }

    /**
     * 设置行数
     *
     * @param rows 行数
     * @return 当前容器
     */
    public GridContainer setRows(Integer rows) {
        if (rows == null) {
            throw new PosterException("grid rows can not be null");
        }
        if (rows <= 0) {
            throw new PosterException("grid rows must be greater than 0");
        }
        if (cellWidth != null || cellHeight != null) {
            throw new PosterException("grid columns/rows can not be used with cellWidth/cellHeight");
        }
        this.rows = rows;
        return this;
    }

    /**
     * 设置固定单元格宽度
     *
     * @param cellWidth 单元格宽度
     * @return 当前容器
     */
    public GridContainer setCellWidth(Integer cellWidth) {
        if (cellWidth == null) {
            throw new PosterException("grid cell width can not be null");
        }
        if (cellWidth <= 0) {
            throw new PosterException("grid cell width must be greater than 0");
        }
        if (columns != null || rows != null) {
            throw new PosterException("grid cellWidth/cellHeight can not be used with columns/rows");
        }
        this.cellWidth = cellWidth;
        return this;
    }

    /**
     * 设置固定单元格高度
     *
     * @param cellHeight 单元格高度
     * @return 当前容器
     */
    public GridContainer setCellHeight(Integer cellHeight) {
        if (cellHeight == null) {
            throw new PosterException("grid cell height can not be null");
        }
        if (cellHeight <= 0) {
            throw new PosterException("grid cell height must be greater than 0");
        }
        if (columns != null || rows != null) {
            throw new PosterException("grid cellWidth/cellHeight can not be used with columns/rows");
        }
        this.cellHeight = cellHeight;
        return this;
    }

    /**
     * 设置行列间距
     *
     * @param gap 行列间距
     * @return 当前容器
     */
    public GridContainer setGap(int gap) {
        if (gap < 0) {
            throw new PosterException("grid gap can not be negative");
        }
        this.gap = gap;
        return this;
    }

    /**
     * 设置单元格内水平对齐方式
     *
     * @param horizontalAlign 水平对齐方式
     * @return 当前容器
     */
    public GridContainer setHorizontalAlign(ItemAlign horizontalAlign) {
        if (horizontalAlign == null) {
            throw new PosterException("grid horizontal align can not be null");
        }
        this.horizontalAlign = horizontalAlign;
        return this;
    }

    /**
     * 设置单元格内垂直对齐方式
     *
     * @param verticalAlign 垂直对齐方式
     * @return 当前容器
     */
    public GridContainer setVerticalAlign(ItemAlign verticalAlign) {
        if (verticalAlign == null) {
            throw new PosterException("grid vertical align can not be null");
        }
        this.verticalAlign = verticalAlign;
        return this;
    }

    /**
     * 获取列数
     *
     * @return 列数
     */
    public Integer getColumns() {
        return columns;
    }

    /**
     * 获取行数
     *
     * @return 行数
     */
    public Integer getRows() {
        return rows;
    }

    /**
     * 获取固定单元格宽度
     *
     * @return 单元格宽度
     */
    public Integer getCellWidth() {
        return cellWidth;
    }

    /**
     * 获取固定单元格高度
     *
     * @return 单元格高度
     */
    public Integer getCellHeight() {
        return cellHeight;
    }

    /**
     * 获取行列间距
     *
     * @return 行列间距
     */
    public int getGap() {
        return gap;
    }

    /**
     * 获取单元格内水平对齐方式
     *
     * @return 水平对齐方式
     */
    public ItemAlign getHorizontalAlign() {
        return horizontalAlign;
    }

    /**
     * 获取单元格内垂直对齐方式
     *
     * @return 垂直对齐方式
     */
    public ItemAlign getVerticalAlign() {
        return verticalAlign;
    }

    @Override
    protected List<ChildLayout> layoutChildren(LayoutContext baseContext, int contentWidth, int contentHeight) {
        List<AbstractElement<?>> flowChildren = new ArrayList<>();
        List<LayoutBox> measuredBoxes = new ArrayList<>();
        List<Dimension> flowDimensions = new ArrayList<>();
        List<AbstractElement<?>> absoluteChildren = new ArrayList<>();
        List<LayoutBox> absoluteBoxes = new ArrayList<>();
        List<Dimension> absoluteDimensions = new ArrayList<>();

        // 先测量全部子元素，并将局部绝对定位子元素从流式布局中分流
        for (AbstractElement<?> child : getChildren()) {
            if (child == null) {
                continue;
            }
            Dimension measured = baseContext.measure(child);
            if (child.getPosition() instanceof LocalAbsolutePosition) {
                // 绝对定位子元素不参与 Grid 排列，直接按内容区坐标解析
                Point point = baseContext.resolvePosition(child, contentWidth, contentHeight,
                        measured.getWidth(), measured.getHeight());
                absoluteBoxes.add(LayoutBox.builder()
                        .x(point.getX()).y(point.getY())
                        .width(measured.getWidth()).height(measured.getHeight())
                        .build());
                absoluteChildren.add(child);
                absoluteDimensions.add(measured);
            } else {
                flowChildren.add(child);
                measuredBoxes.add(LayoutBox.builder()
                        .width(measured.getWidth()).height(measured.getHeight())
                        .build());
                flowDimensions.add(measured);
            }
        }

        // 仅对流式子元素执行 Grid 单元格排列
        List<LayoutBox> arranged = layoutEngine.layout(measuredBoxes, contentWidth, contentHeight,
                columns, rows, cellWidth, cellHeight, gap, horizontalAlign, verticalAlign);
        List<ChildLayout> layouts = new ArrayList<>(flowChildren.size() + absoluteChildren.size());
        for (int i = 0; i < flowChildren.size(); i++) {
            LayoutBox box = arranged.get(i);
            Dimension measured = flowDimensions.get(i);
            LayoutBox layoutBox = LayoutBox.builder()
                    .x(box.getX()).y(box.getY())
                    .width(measured.getWidth()).height(measured.getHeight())
                    .build();
            layouts.add(new ChildLayout(flowChildren.get(i), layoutBox, measured));
        }
        for (int i = 0; i < absoluteChildren.size(); i++) {
            layouts.add(new ChildLayout(absoluteChildren.get(i), absoluteBoxes.get(i), absoluteDimensions.get(i)));
        }
        // 合并后按 zIndex 稳定排序，相同层级保持添加顺序
        layouts.sort(Comparator.comparingInt(layout -> layout.getElement().getZIndex()));
        return layouts;
    }
}
