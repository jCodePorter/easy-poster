package com.bytefuture.easy.poster.element.advance;

import com.bytefuture.easy.poster.element.AbstractDimensionElement;
import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Dimension;
import com.bytefuture.easy.poster.geometry.Direction;
import com.bytefuture.easy.poster.geometry.Margin;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.geometry.Position;
import com.bytefuture.easy.poster.layout.LayoutBox;
import com.bytefuture.easy.poster.layout.LayoutConstraints;
import com.bytefuture.easy.poster.layout.LayoutContext;
import com.bytefuture.easy.poster.model.CornerRadius;
import com.bytefuture.easy.poster.model.LineStyle;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.utils.RotateUtils;
import com.bytefuture.easy.tool.support.ColorUtils;
import lombok.Getter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 通用容器元素，支持内边距、背景、边框、圆角、裁剪与子元素局部布局
 *
 * @author biaoy
 * @since 0.4.0
 */
@Getter
public class ContainerElement<T extends ContainerElement<T>> extends AbstractDimensionElement<T> {

    /**
     * 子元素集合，按添加顺序保存
     */
    private final List<AbstractElement<?>> children = new ArrayList<>();

    /**
     * 内边距
     */
    private Margin padding = Margin.of(0);

    /**
     * 边框宽度
     */
    private double borderSize = 0;

    /**
     * 边框颜色
     */
    private Color borderColor;

    /**
     * 边框样式
     */
    private LineStyle borderStyle;

    /**
     * 四角独立圆角
     */
    private CornerRadius cornerRadius;

    /**
     * 是否裁剪超出容器内容范围的内容
     */
    private boolean clipContent = false;

    /**
     * 最近一次布局缓存的子元素布局顺序列表
     */
    private transient List<ChildLayout> cachedLayouts;

    /**
     * 使用固定宽高创建容器
     *
     * @param width  容器宽度
     * @param height 容器高度
     */
    public ContainerElement(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new PosterException("container width and height must be greater than 0");
        }
        this.width = width;
        this.height = height;
        this.color = null;
    }

    /**
     * 创建固定宽高的通用容器
     *
     * @param width  容器宽度
     * @param height 容器高度
     * @return 通用容器
     */
    public static ContainerElement<?> of(int width, int height) {
        return new BaseContainer(width, height);
    }

    /**
     * 通用容器默认实现类型
     */
    private static final class BaseContainer extends ContainerElement<BaseContainer> {
        private BaseContainer(int width, int height) {
            super(width, height);
        }
    }

    @SuppressWarnings("unchecked")
    private T self() {
        return (T) this;
    }

    /**
     * 设置内边距
     *
     * @param padding 内边距
     * @return 当前容器
     */
    public T setPadding(Margin padding) {
        if (padding == null) {
            throw new PosterException("container padding can not be null");
        }
        validatePadding(padding);
        this.padding = padding;
        return self();
    }

    /**
     * 设置边框宽度
     *
     * @param borderSize 边框宽度
     * @return 当前容器
     */
    public T setBorderSize(int borderSize) {
        if (borderSize < 0) {
            throw new PosterException("container border size can not be negative");
        }
        this.borderSize = borderSize;
        return self();
    }

    /**
     * 设置边框颜色
     *
     * @param color 边框颜色
     * @return 当前容器
     */
    public T setBorderColor(Color color) {
        this.borderColor = color;
        return self();
    }

    /**
     * 设置边框颜色，十六进制模式
     *
     * @param color 颜色，比如 #FF0000
     * @return 当前容器
     */
    public T setBorderColor(String color) {
        this.borderColor = ColorUtils.hexToColor(color);
        return self();
    }

    /**
     * 设置边框样式
     *
     * @param style 边框样式
     * @return 当前容器
     */
    public T setBorderStyle(LineStyle style) {
        this.borderStyle = style;
        return self();
    }

    /**
     * 设置四角圆角
     *
     * @param cornerRadius 四角圆角
     * @return 当前容器
     */
    public T setCornerRadius(CornerRadius cornerRadius) {
        this.cornerRadius = cornerRadius;
        return self();
    }

    /**
     * 设置四角统一圆角
     *
     * @param radius 圆角半径
     * @return 当前容器
     */
    public T setCornerRadius(int radius) {
        this.cornerRadius = CornerRadius.of(radius);
        return self();
    }

    /**
     * 设置是否裁剪超出容器范围的内容
     *
     * @param clipContent 是否裁剪
     * @return 当前容器
     */
    public T setClipContent(boolean clipContent) {
        this.clipContent = clipContent;
        return self();
    }

    /**
     * 添加子元素
     *
     * @param child 子元素
     * @return 当前容器
     */
    public T addChild(AbstractElement<?> child) {
        if (child == null) {
            throw new PosterException("container child can not be null");
        }
        children.add(child);
        return self();
    }

    /**
     * 批量添加子元素
     *
     * @param children 子元素集合
     * @return 当前容器
     */
    public T addChildren(AbstractElement<?>... children) {
        if (children == null) {
            return self();
        }
        for (AbstractElement<?> child : children) {
            addChild(child);
        }
        return self();
    }

    /**
     * 移除指定的子元素引用
     *
     * @param child 子元素
     * @return 移除成功返回 true
     */
    public boolean removeChild(AbstractElement<?> child) {
        if (child == null) {
            return false;
        }
        for (int i = 0; i < children.size(); i++) {
            if (children.get(i) == child) {
                children.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * 清空全部子元素
     */
    public void clearChildren() {
        children.clear();
    }

    /**
     * 获取只读子元素视图，保持添加顺序
     *
     * @return 只读子元素列表
     */
    public List<AbstractElement<?>> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /**
     * 获取内容区宽度
     *
     * @return 内容区宽度
     */
    public int getContentWidth() {
        return width - padding.getMarginLeft() - padding.getMarginRight();
    }

    /**
     * 获取内容区高度
     *
     * @return 内容区高度
     */
    public int getContentHeight() {
        return height - padding.getMarginTop() - padding.getMarginBottom();
    }

    /**
     * 校验内边距合法且内容区尺寸大于 0
     *
     * @param padding 内边距
     */
    protected void validatePadding(Margin padding) {
        if (padding.getMarginLeft() < 0 || padding.getMarginTop() < 0
                || padding.getMarginRight() < 0 || padding.getMarginBottom() < 0) {
            throw new PosterException("container padding can not be negative");
        }
        int contentWidth = width - padding.getMarginLeft() - padding.getMarginRight();
        int contentHeight = height - padding.getMarginTop() - padding.getMarginBottom();
        if (contentWidth <= 0 || contentHeight <= 0) {
            throw new PosterException("container content area must be greater than 0");
        }
    }

    @Override
    public Dimension calculateDimension(PosterContext context, int posterWidth, int posterHeight) {
        Point point = position == null
                ? Point.of(0, 0)
                : position.calculate(posterWidth, posterHeight, width, height);
        LayoutContext root = new LayoutContext(context, LayoutConstraints.of(posterWidth, posterHeight), 0);
        cachedLayouts = layoutChildren(root, getContentWidth(), getContentHeight());
        Dimension result = Dimension.builder()
                .width(width)
                .height(height)
                .point(point)
                .build();
        if (rotate != 0) {
            int[] bounds = RotateUtils.newBounds(width, height, rotate);
            result.setRotateWidth(bounds[0]);
            result.setRotateHeight(bounds[1]);
        }
        return result;
    }

    @Override
    public Dimension measure(LayoutContext context) {
        LayoutContext childContext = context.nested(getContentWidth(), getContentHeight());
        cachedLayouts = layoutChildren(childContext, getContentWidth(), getContentHeight());
        return super.measure(context);
    }

    /**
     * 计算子元素在内容区内的布局结果
     *
     * @param baseContext 布局上下文
     * @param contentWidth 内容区宽度
     * @param contentHeight 内容区高度
     * @return 按 zIndex 稳定排序后的子元素布局列表
     */
    protected List<ChildLayout> layoutChildren(LayoutContext baseContext, int contentWidth, int contentHeight) {
        List<ChildLayout> layouts = new ArrayList<>(children.size());
        for (AbstractElement<?> child : children) {
            if (child == null) {
                continue;
            }
            // 子元素局部测量统一以内容区左上角为原点
            Dimension measured = baseContext.measure(child);
            Point position = baseContext.resolvePosition(child, contentWidth, contentHeight,
                    measured.getWidth(), measured.getHeight());
            LayoutBox box = LayoutBox.builder()
                    .x(position.getX())
                    .y(position.getY())
                    .width(measured.getWidth())
                    .height(measured.getHeight())
                    .build();
            layouts.add(new ChildLayout(child, box, measured));
        }
        // 稳定排序保证相同 zIndex 的子元素维持添加顺序
        layouts.sort(Comparator.comparingInt(layout -> layout.element.getZIndex()));
        return layouts;
    }

    /**
     * 创建渲染用的子元素尺寸对象，坐标点取自布局盒
     *
     * @param layout 子元素布局
     * @return 渲染尺寸
     */
    protected Dimension toRenderDimension(ChildLayout layout) {
        Dimension measured = layout.dimension;
        Dimension render = Dimension.builder()
                .width(measured.getWidth())
                .height(measured.getHeight())
                .xOffset(measured.getXOffset())
                .yOffset(measured.getYOffset())
                .point(Point.of(layout.box.getX(), layout.box.getY()))
                .build();
        if (measured.getRotateWidth() != 0 || measured.getRotateHeight() != 0) {
            render.setRotateWidth(measured.getRotateWidth());
            render.setRotateHeight(measured.getRotateHeight());
        }
        return render;
    }

    @Override
    public Point doRender(PosterContext context, Dimension dimension, int posterWidth, int posterHeight) {
        if (cachedLayouts == null) {
            LayoutContext root = new LayoutContext(context,
                    LayoutConstraints.of(posterWidth, posterHeight), 0);
            cachedLayouts = layoutChildren(root, getContentWidth(), getContentHeight());
        }
        Point point = dimension.getPoint();
        Graphics2D target = context.getGraphics();
        if (alpha == 1F) {
            // 不透明容器直接平移局部坐标系绘制，旋转时保持矢量描边清晰并避免离屏图层开销
            Graphics2D local = (Graphics2D) target.create();
            try {
                if (rotate != 0) {
                    double cx = point.getX() + width / 2.0d;
                    double cy = point.getY() + height / 2.0d;
                    local.rotate(Math.toRadians(rotate), cx, cy);
                }
                local.translate(point.getX(), point.getY());
                renderContainer(local, context);
            } finally {
                local.dispose();
            }
        } else {
            // 透明度或旋转容器先绘制到离屏图层，再整体合成到目标画布
            renderToLayer(target, context, dimension, point);
        }
        return point;
    }

    /**
     * 使用离屏图层按整体透明度与旋转合成容器
     *
     * @param target    目标图形上下文
     * @param context   海报上下文
     * @param dimension 容器尺寸
     * @param point     容器绝对坐标
     */
    private void renderToLayer(Graphics2D target, PosterContext context, Dimension dimension, Point point) {
        int layerScale = rotate != 0 ? 2 : 1;
        BufferedImage layer = new BufferedImage(width * layerScale, height * layerScale,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D lg = layer.createGraphics();
        try {
            lg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            lg.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            if (layerScale > 1) {
                lg.scale(layerScale, layerScale);
            }
            renderContainer(lg, context);
        } finally {
            lg.dispose();
        }
        Graphics2D composite = (Graphics2D) target.create();
        try {
            composite.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            if (rotate != 0) {
                composite.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                double cx = point.getX() + width / 2.0d;
                double cy = point.getY() + height / 2.0d;
                composite.rotate(Math.toRadians(rotate), cx, cy);
            }
            if (layerScale > 1) {
                composite.drawImage(layer, point.getX(), point.getY(), width, height, null);
            } else {
                composite.drawImage(layer, point.getX(), point.getY(), null);
            }
        } finally {
            composite.dispose();
        }
    }

    /**
     * 在当前局部图形上下文中绘制容器背景、子元素与边框
     *
     * @param graphics 局部图形上下文，原点为容器左上角
     * @param context  海报上下文
     */
    protected void renderContainer(Graphics2D graphics, PosterContext context) {
        Shape shape = buildShape(0, 0, width, height);
        Dimension localDimension = Dimension.builder()
                .width(width)
                .height(height)
                .point(Point.of(0, 0))
                .build();
        PosterContext localContext = buildLocalContext(context, graphics);

        // 先绘制阴影与背景，再在裁剪区域中绘制子元素，最后统一描边
        if (shadow != null) {
            applyShadow(localContext, shape);
        }
        if (gradient != null) {
            graphics.setPaint(gradient.toGradient(localDimension));
            graphics.fill(shape);
        } else if (color != null) {
            graphics.setColor(color);
            graphics.fill(shape);
        }

        Shape savedClip = graphics.getClip();
        if (clipContent) {
            // 裁剪范围限定为容器轮廓，圆角容器同样生效
            graphics.clip(shape);
        }
        renderChildren(graphics, context);
        graphics.setClip(savedClip);

        if (borderSize > 0 && borderColor != null) {
            graphics.setColor(borderColor);
            Stroke savedStroke = graphics.getStroke();
            if (borderStyle != null) {
                graphics.setStroke(borderStyle.toStroke((int) borderSize));
            } else {
                graphics.setStroke(new BasicStroke((float) borderSize));
            }
            graphics.draw(shape);
            graphics.setStroke(savedStroke);
        }
    }

    /**
     * 在内容区局部坐标系中绘制子元素
     *
     * @param graphics 局部图形上下文
     * @param context  海报上下文
     */
    protected void renderChildren(Graphics2D graphics, PosterContext context) {
        if (cachedLayouts == null) {
            return;
        }
        AffineTransform savedTransform = graphics.getTransform();
        // 子元素坐标相对内容区，渲染前统一平移内边距偏移
        graphics.translate(padding.getMarginLeft(), padding.getMarginTop());
        try {
            for (ChildLayout layout : cachedLayouts) {
                AbstractElement<?> child = layout.element;
                PosterContext childContext = buildLocalContext(context, graphics);
                Dimension childDimension = toRenderDimension(layout);
                child.beforeRender(childContext);
                child.doRender(childContext, childDimension, getContentWidth(), getContentHeight());
                child.afterRender(childContext);
            }
        } finally {
            graphics.setTransform(savedTransform);
        }
    }

    private PosterContext buildLocalContext(PosterContext source, Graphics2D graphics) {
        PosterContext local = new PosterContext();
        local.setEasyPoster(source.getEasyPoster());
        local.setConfig(source.getConfig());
        local.setGraphics(graphics);
        return local;
    }

    /**
     * 构建容器圆角矩形或直角矩形轮廓
     *
     * @param x      x 坐标
     * @param y      y 坐标
     * @param w      宽度
     * @param h      高度
     * @return 容器形状
     */
    protected Shape buildShape(int x, int y, int w, int h) {
        if (cornerRadius != null) {
            // 圆角半径不超过容器边长，避免圆角相互挤压产生畸形路径
            int tl = Math.min(cornerRadius.getTopLeft(), Math.min(w, h));
            int tr = Math.min(cornerRadius.getTopRight(), Math.min(w, h));
            int br = Math.min(cornerRadius.getBottomRight(), Math.min(w, h));
            int bl = Math.min(cornerRadius.getBottomLeft(), Math.min(w, h));
            Path2D path = new Path2D.Double();
            path.moveTo(x + tl, y);
            path.lineTo(x + w - tr, y);
            path.quadTo(x + w, y, x + w, y + tr);
            path.lineTo(x + w, y + h - br);
            path.quadTo(x + w, y + h, x + w - br, y + h);
            path.lineTo(x + bl, y + h);
            path.quadTo(x, y + h, x, y + h - bl);
            path.lineTo(x, y + tl);
            path.quadTo(x, y, x + tl, y);
            path.closePath();
            return path;
        }
        return new java.awt.geom.Rectangle2D.Double(x, y, w, h);
    }

    /**
     * 子元素布局缓存项
     */
    protected static final class ChildLayout {
        /**
         * 子元素
         */
        private final AbstractElement<?> element;

        /**
         * 相对内容区原点的布局盒
         */
        private final LayoutBox box;

        /**
         * 测量尺寸
         */
        private final Dimension dimension;

        protected ChildLayout(AbstractElement<?> element, LayoutBox box, Dimension dimension) {
            this.element = element;
            this.box = box;
            this.dimension = dimension;
        }

        /**
         * 获取子元素
         *
         * @return 子元素
         */
        public AbstractElement<?> getElement() {
            return element;
        }

        /**
         * 获取布局盒
         *
         * @return 布局盒
         */
        public LayoutBox getBox() {
            return box;
        }

        /**
         * 获取测量尺寸
         *
         * @return 测量尺寸
         */
        public Dimension getDimension() {
            return dimension;
        }
    }
}
