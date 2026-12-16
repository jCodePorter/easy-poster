package com.bytefuture.easy.poster;

import com.bytefuture.easy.poster.element.AbstractElement;
import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.RepeatElement;
import com.bytefuture.easy.poster.element.basic.*;
import com.bytefuture.easy.poster.element.chart.BarChartElement;
import com.bytefuture.easy.poster.element.chart.FunnelChartElement;
import com.bytefuture.easy.poster.element.chart.LineChartElement;
import com.bytefuture.easy.poster.element.chart.PieChartElement;
import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.geometry.Point;
import com.bytefuture.easy.poster.model.Config;
import com.bytefuture.easy.poster.options.PosterOptions;
import com.bytefuture.easy.poster.model.PosterContext;
import com.bytefuture.easy.poster.model.PosterListener;
import com.bytefuture.easy.poster.format.ImagePosterEncoder;
import com.bytefuture.easy.poster.format.OutputFormat;
import com.bytefuture.easy.poster.format.PdfPosterEncoder;
import com.bytefuture.easy.poster.format.PosterEncoder;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 画布
 *
 * @author biaoy
 * @since 2025/02/20
 */
public class EasyPoster {
    /**
     * 待绘制的元素集合
     */
    private final List<IElement> renderedElements = new ArrayList<>();

    /**
     * 海报宽度
     */
    private final int posterWidth;

    /**
     * 海报高度
     */
    private final int posterHeight;

    /**
     * 海报监听
     */
    @Setter
    private PosterListener posterListener;

    /**
     * 全局配置
     */
    @Getter
    private final Config config = new Config();

    /**
     * 画布配置
     */
    @Getter
    private final PosterOptions options;

    /**
     * EasyPoster构造方法
     *
     * @param posterWidth  宽
     * @param posterHeight 高
     */
    public EasyPoster(int posterWidth, int posterHeight) {
        this(PosterOptions.builder()
                .size(posterWidth, posterHeight)
                .build());
    }

    /**
     * EasyPoster构造方法
     *
     * @param backgroundImg 背景图
     */
    public EasyPoster(BufferedImage backgroundImg) {
        this(PosterOptions.builder()
                .size(backgroundImg.getWidth(), backgroundImg.getHeight())
                .build());
        addImageElement(backgroundImg);
    }

    /**
     * EasyPoster构造方法
     *
     * @param options 画布配置
     */
    public EasyPoster(PosterOptions options) {
        if (options == null) {
            throw new PosterException("options can not be null");
        }
        this.options = options;
        this.posterWidth = options.getWidth();
        this.posterHeight = options.getHeight();
    }

    /**
     * 添加元素
     */
    public void addElement(IElement element) {
        if (element == null) {
            throw new PosterException("element can not be null");
        }
        // 已设置 id 的元素在画布内必须唯一，未设置 id 的元素不受限制
        ensureUniqueId(element.getId(), -1);
        renderedElements.add(element);
    }

    /**
     * 获取已添加的元素
     *
     * @return 只读元素列表
     */
    public List<IElement> getElements() {
        return Collections.unmodifiableList(renderedElements);
    }

    /**
     * 按 id 获取元素
     *
     * @param id 元素标识
     * @return 匹配的元素，不存在时返回 null
     */
    public IElement getElement(String id) {
        int index = indexOfElement(id);
        return index < 0 ? null : renderedElements.get(index);
    }

    /**
     * 按条件查找元素
     *
     * @param predicate 匹配条件
     * @return 不可变结果快照列表，保持插入顺序
     */
    public List<IElement> findElements(Predicate<IElement> predicate) {
        if (predicate == null) {
            throw new PosterException("element predicate can not be null");
        }
        List<IElement> result = new ArrayList<>();
        for (IElement element : renderedElements) {
            if (predicate.test(element)) {
                result.add(element);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * 按 id 移除元素
     *
     * @param id 元素标识
     * @return 被移除的元素，不存在时返回 null
     */
    public IElement removeElement(String id) {
        int index = indexOfElement(id);
        if (index < 0) {
            return null;
        }
        return renderedElements.remove(index);
    }

    /**
     * 按引用移除元素
     *
     * @param element 待移除元素
     * @return 移除成功返回 true
     */
    public boolean removeElement(IElement element) {
        if (element == null) {
            return false;
        }
        for (int i = 0; i < renderedElements.size(); i++) {
            if (renderedElements.get(i) == element) {
                renderedElements.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * 按 id 更新元素
     *
     * @param id      元素标识
     * @param updater 更新操作
     * @return 找到元素并执行更新时返回 true
     */
    public boolean updateElement(String id, Consumer<IElement> updater) {
        if (updater == null) {
            throw new PosterException("element updater can not be null");
        }
        int index = indexOfElement(id);
        if (index < 0) {
            return false;
        }
        IElement target = renderedElements.get(index);
        updater.accept(target);
        // 更新回调可能修改 id，需排除自身下标重新校验唯一性
        ensureUniqueId(target.getId(), index);
        return true;
    }

    /**
     * 按 id 替换元素，保持原位置顺序
     *
     * @param id          元素标识
     * @param replacement 替换元素
     * @return 被替换的原元素，未找到时返回 null
     */
    public IElement replaceElement(String id, IElement replacement) {
        if (replacement == null) {
            throw new PosterException("replacement element can not be null");
        }
        int index = indexOfElement(id);
        if (index < 0) {
            return null;
        }
        IElement previous = renderedElements.get(index);
        if (replacement.getId() == null && previous.getId() != null) {
            // 替换元素未指定 id 时继承原标识，保证按 id 引用关系不断裂
            assignId(replacement, previous.getId());
        }
        ensureUniqueId(replacement.getId(), index);
        renderedElements.set(index, replacement);
        return previous;
    }

    /**
     * 清空全部元素
     */
    public void clearElements() {
        renderedElements.clear();
    }

    /**
     * 添加文本
     *
     * @param text 文本
     */
    public TextElement addTextElement(String text) {
        TextElement textElement = new TextElement(text);
        renderedElements.add(textElement);
        return textElement;
    }

    /**
     * 添加图片
     *
     * @param input 输入的图片
     */
    public ImageElement addImageElement(BufferedImage input) {
        ImageElement textElement = new ImageElement(input);
        renderedElements.add(textElement);
        return textElement;
    }

    /**
     * 添加矩形
     *
     * @param width  宽度
     * @param height 高度
     */
    public RectangleElement addRectangleElement(int width, int height) {
        RectangleElement rectElement = new RectangleElement(width, height);
        renderedElements.add(rectElement);
        return rectElement;
    }

    /**
     * 添加圆形
     *
     * @param radius 半径
     */
    public CircleElement addCircleElement(int radius) {
        CircleElement circleElement = new CircleElement(radius);
        renderedElements.add(circleElement);
        return circleElement;
    }

    /**
     * 添加椭圆
     *
     * @param width  宽度
     * @param height 高度
     */
    public CircleElement addOvalElement(int width, int height) {
        CircleElement circleElement = new CircleElement(width, height);
        renderedElements.add(circleElement);
        return circleElement;
    }

    public LineElement addLineElement(Point start, Point end) {
        LineElement lineElement = new LineElement(start, end);
        renderedElements.add(lineElement);
        return lineElement;
    }

    public BarChartElement addBarChartElement(int width, int height) {
        BarChartElement barChartElement = new BarChartElement(width, height);
        renderedElements.add(barChartElement);
        return barChartElement;
    }

    public LineChartElement addLineChartElement(int width, int height) {
        LineChartElement lineChartElement = new LineChartElement(width, height);
        renderedElements.add(lineChartElement);
        return lineChartElement;
    }

    /**
     * 添加饼图元素。
     *
     * @param width  元素宽度
     * @param height 元素高度
     * @return 饼图元素
     */
    public PieChartElement addPieChartElement(int width, int height) {
        PieChartElement pieChartElement = new PieChartElement(width, height);
        renderedElements.add(pieChartElement);
        return pieChartElement;
    }

    /**
     * 创建漏斗图元素
     *
     * @param width  元素宽度
     * @param height 元素高度
     * @return 漏斗图元素
     */
    public FunnelChartElement addFunnelChartElement(int width, int height) {
        FunnelChartElement funnelChartElement = new FunnelChartElement(width, height);
        renderedElements.add(funnelChartElement);
        return funnelChartElement;
    }

    /**
     * 渲染图片，返回图片对象
     */
    private BufferedImage render() throws Exception {
        BufferedImage baseImg = new BufferedImage(posterWidth, posterHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = baseImg.createGraphics();
        try {
            // 抗锯齿
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            options.getBackground().paint(g, posterWidth, posterHeight);

            // 创建PosterContext
            PosterContext posterContext = buildPosterContext(g);

            // 循环绘制各元素
            for (IElement element : elementsInRenderOrder()) {
                element.render(posterContext, posterWidth, posterHeight);
            }
        } finally {
            g.dispose();
        }
        return baseImg;
    }

    private PosterContext buildPosterContext(Graphics2D g) {
        PosterContext posterContext = new PosterContext();
        posterContext.setConfig(config);
        posterContext.setEasyPoster(this);
        posterContext.setGraphics(g);
        return posterContext;
    }

    /**
     * 按 zIndex 稳定排序获取渲染顺序快照
     *
     * @return 渲染顺序元素列表
     */
    private List<IElement> elementsInRenderOrder() {
        List<IElement> ordered = new ArrayList<>(renderedElements);
        // 拷贝后按 zIndex 稳定排序，不改变原始插入顺序
        ordered.sort(Comparator.comparingInt(IElement::getZIndex));
        return ordered;
    }

    /**
     * 查找非空 id 对应的元素下标
     *
     * @param id 元素标识
     * @return 元素下标，未找到返回 -1
     */
    private int indexOfElement(String id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < renderedElements.size(); i++) {
            IElement element = renderedElements.get(i);
            if (element != null && id.equals(element.getId())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 校验元素 id 在集合中唯一
     *
     * @param id           待校验元素标识
     * @param excludeIndex 排除的元素下标
     */
    private void ensureUniqueId(String id, int excludeIndex) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < renderedElements.size(); i++) {
            // 排除自身下标，允许更新或替换时保留原 id
            if (i == excludeIndex) {
                continue;
            }
            IElement existing = renderedElements.get(i);
            if (existing != null && id.equals(existing.getId())) {
                throw new PosterException("duplicate element id: " + id);
            }
        }
    }

    /**
     * 为替换元素继承原元素标识
     *
     * @param element 目标元素
     * @param id      需要继承的标识
     */
    private void assignId(IElement element, String id) {
        if (element instanceof AbstractElement) {
            ((AbstractElement<?>) element).setId(id);
        } else if (element instanceof RepeatElement) {
            // RepeatElement 独立实现 IElement，需单独回填标识
            ((RepeatElement) element).setId(id);
        } else {
            throw new PosterException("element id can not be inherited: "
                    + element.getClass().getSimpleName());
        }
    }

    public void asFile(String format, String filePath) {
        OutputFormat outputFormat = OutputFormat.of(format);
        try (OutputStream output = new FileOutputStream(filePath)) {
            resolveEncoder(outputFormat).encode(renderImage(), options, output);
        } catch (Exception e) {
            throw new PosterException(e);
        }
    }

    public byte[] asBytes(String format) {
        OutputFormat outputFormat = OutputFormat.of(format);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            resolveEncoder(outputFormat).encode(renderImage(), options, output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new PosterException(e);
        }
    }

    /**
     * 渲染为图片对象
     *
     * @return 渲染结果
     */
    public BufferedImage asImage() {
        try {
            return renderImage();
        } catch (Exception e) {
            throw new PosterException(e);
        }
    }

    private BufferedImage renderImage() throws Exception {
        BufferedImage image = this.render();
        if (posterListener != null) {
            image = posterListener.beforeOut(image);
        }
        return image;
    }

    private PosterEncoder resolveEncoder(OutputFormat format) {
        if (format == OutputFormat.PDF) {
            return new PdfPosterEncoder();
        }
        return new ImagePosterEncoder(format);
    }
}
