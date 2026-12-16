package com.bytefuture.easy.poster.element.advance;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.LocalAbsolutePosition;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.layout.FlexLayoutEngine;
import com.bytefuture.easy.poster.layout.LayoutBox;
import com.bytefuture.easy.poster.layout.LayoutContext;
import com.bytefuture.easy.poster.model.FlexDirection;
import com.bytefuture.easy.poster.model.FlexWrap;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.model.JustifyContent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 弹性布局容器
 *
 * @author biaoy
 * @since 0.4.0
 */
public class FlexContainer extends ContainerElement<FlexContainer> {

    /**
     * 主轴方向
     */
    private FlexDirection direction = FlexDirection.ROW;

    /**
     * 主轴与交叉轴间距
     */
    private int gap = 0;

    /**
     * 主轴对齐方式
     */
    private JustifyContent justifyContent = JustifyContent.START;

    /**
     * 交叉轴对齐方式
     */
    private ItemAlign alignItems = ItemAlign.START;

    /**
     * 是否允许换行
     */
    private boolean wrap = false;

    /**
     * Flex 布局计算引擎
     */
    private final transient FlexLayoutEngine layoutEngine = new FlexLayoutEngine();

    /**
     * 使用固定宽高创建 Flex 容器
     *
     * @param width  容器宽度
     * @param height 容器高度
     */
    public FlexContainer(int width, int height) {
        super(width, height);
    }

    /**
     * 创建固定宽高的 Flex 容器
     *
     * @param width  容器宽度
     * @param height 容器高度
     * @return Flex 容器
     */
    public static FlexContainer of(int width, int height) {
        return new FlexContainer(width, height);
    }

    /**
     * 设置主轴方向
     *
     * @param direction 主轴方向
     * @return 当前容器
     */
    public FlexContainer setDirection(FlexDirection direction) {
        if (direction == null) {
            throw new PosterException("flex direction can not be null");
        }
        this.direction = direction;
        return this;
    }

    /**
     * 设置主轴与交叉轴间距
     *
     * @param gap 间距
     * @return 当前容器
     */
    public FlexContainer setGap(int gap) {
        if (gap < 0) {
            throw new PosterException("flex gap can not be negative");
        }
        this.gap = gap;
        return this;
    }

    /**
     * 设置主轴对齐方式
     *
     * @param justifyContent 主轴对齐方式
     * @return 当前容器
     */
    public FlexContainer setJustifyContent(JustifyContent justifyContent) {
        if (justifyContent == null) {
            throw new PosterException("flex justify content can not be null");
        }
        this.justifyContent = justifyContent;
        return this;
    }

    /**
     * 设置交叉轴对齐方式
     *
     * @param alignItems 交叉轴对齐方式
     * @return 当前容器
     */
    public FlexContainer setAlignItems(ItemAlign alignItems) {
        if (alignItems == null) {
            throw new PosterException("flex align items can not be null");
        }
        this.alignItems = alignItems;
        return this;
    }

    /**
     * 设置是否换行
     *
     * @param wrap 是否换行
     * @return 当前容器
     */
    public FlexContainer setWrap(boolean wrap) {
        this.wrap = wrap;
        return this;
    }

    /**
     * 设置换行策略
     *
     * @param wrap 换行策略
     * @return 当前容器
     */
    public FlexContainer setWrap(FlexWrap wrap) {
        if (wrap == null) {
            throw new PosterException("flex wrap can not be null");
        }
        this.wrap = wrap == FlexWrap.WRAP;
        return this;
    }

    /**
     * 获取当前主轴方向
     *
     * @return 主轴方向
     */
    public FlexDirection getDirection() {
        return direction;
    }

    /**
     * 获取当前间距
     *
     * @return 间距
     */
    public int getGap() {
        return gap;
    }

    /**
     * 获取当前主轴对齐方式
     *
     * @return 主轴对齐方式
     */
    public JustifyContent getJustifyContent() {
        return justifyContent;
    }

    /**
     * 获取当前交叉轴对齐方式
     *
     * @return 交叉轴对齐方式
     */
    public ItemAlign getAlignItems() {
        return alignItems;
    }

    /**
     * 获取是否换行
     *
     * @return 是否换行
     */
    public boolean isWrap() {
        return wrap;
    }

    @Override
    protected List<ChildLayout> layoutChildren(LayoutContext baseContext, int contentWidth, int contentHeight) {
        List<AbstractElement<?>> flowChildren = new ArrayList<>();
        List<LayoutBox> measuredBoxes = new ArrayList<>();
        List<Dimension> flowDimensions = new ArrayList<>();
        List<LayoutBox> absoluteBoxes = new ArrayList<>();
        List<AbstractElement<?>> absoluteChildren = new ArrayList<>();
        List<Dimension> absoluteDimensions = new ArrayList<>();

        // 先测量全部子元素，并将局部绝对定位子元素从流式布局中分流
        for (AbstractElement<?> child : getChildren()) {
            if (child == null) {
                continue;
            }
            Dimension measured = baseContext.measure(child);
            if (child.getPosition() instanceof LocalAbsolutePosition) {
                // 绝对定位子元素不参与 Flex 排列，直接按内容区坐标解析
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

        // 仅对流式子元素执行 Flex 主轴与交叉轴排列
        List<LayoutBox> arranged = layoutEngine.layout(measuredBoxes, contentWidth, contentHeight,
                direction, gap, justifyContent, alignItems, wrap);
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
