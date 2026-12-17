package com.bytefuture.easy.poster.element.basic.text.layout;

import com.bytefuture.easy.poster.element.basic.text.style.ResolvedStyleContext;
import com.bytefuture.easy.poster.element.basic.text.style.ResolvedTextSpan;
import com.bytefuture.easy.poster.element.basic.text.style.ResolvedTextStyle;
import com.bytefuture.easy.poster.element.basic.text.style.TextBlockStyle;
import lombok.Getter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 多行文本自适应字号搜索器
 * 按宽高约束从基准字号递减搜索最大可用字号，不修改原始样式
 *
 * @author biaoy
 * @since 0.4.1
 */
public class TextAutoFitter {

    private final TextSplitter splitter = new TextSplitter();

    private final TextMeasurer measurer = new TextMeasurer();

    /**
     * 搜索满足目标宽高的最大字号
     *
     * @param graphics     图形上下文
     * @param baseContext  基础样式解析结果
     * @param fitWidth     适配宽度
     * @param fitHeight    适配高度
     * @param minFontSize  最小字号
     * @return 适配结果
     */
    public FitResult fit(Graphics2D graphics, ResolvedStyleContext baseContext,
                         int fitWidth, int fitHeight, int minFontSize) {
        int baseFontSize = baseContext.getBaseFont().getSize();
        if (baseFontSize <= 0) {
            baseFontSize = 1;
        }
        int lower = Math.min(minFontSize, baseFontSize);
        lower = Math.max(lower, 1);

        ResolvedStyleContext fallbackContext = null;
        for (int candidate = baseFontSize; candidate >= lower; candidate--) {
            ResolvedStyleContext candidateContext = buildCandidate(baseContext, baseFontSize, candidate);
            if (fits(graphics, candidateContext, fitWidth, fitHeight)) {
                return new FitResult(candidateContext, candidate, false);
            }
            if (candidate == lower) {
                fallbackContext = candidateContext;
            }
        }
        if (fallbackContext == null) {
            fallbackContext = buildCandidate(baseContext, baseFontSize, lower);
        }
        return new FitResult(fallbackContext, lower, true);
    }

    /**
     * 基于基础样式构建候选字号样式
     *
     * @param baseContext  基础样式解析结果
     * @param baseFontSize 基准字号
     * @param candidate    候选字号
     * @return 候选样式解析结果
     */
    private ResolvedStyleContext buildCandidate(ResolvedStyleContext baseContext, int baseFontSize, int candidate) {
        TextBlockStyle styleCopy = baseContext.getBlockStyle().copy();
        Font candidateBaseFont = baseContext.getBaseFont().deriveFont((float) candidate);
        if (styleCopy.getFont() == null) {
            styleCopy.setFontSize(candidate);
        } else {
            styleCopy.setFont(candidateBaseFont);
        }

        List<ResolvedTextSpan> candidateSpans = new ArrayList<>();
        for (ResolvedTextSpan span : baseContext.getResolvedTextSpans()) {
            ResolvedTextStyle style = span.getStyle();
            int spanBaseSize = style.getFont().getSize();
            int scaledSize = (int) Math.round(spanBaseSize * (double) candidate / baseFontSize);
            scaledSize = Math.max(1, scaledSize);
            Font scaledFont = style.getFont().deriveFont((float) scaledSize);
            candidateSpans.add(new ResolvedTextSpan(span.getText(), style.withFont(scaledFont)));
        }
        return new ResolvedStyleContext(candidateBaseFont, baseContext.getDefaultColor(),
                candidateSpans, styleCopy);
    }

    /**
     * 判断候选样式在目标宽高内是否不溢出
     *
     * @param graphics       图形上下文
     * @param candidate      候选样式解析结果
     * @param fitWidth       适配宽度
     * @param fitHeight      适配高度
     * @return 满足约束返回 true
     */
    private boolean fits(Graphics2D graphics, ResolvedStyleContext candidate, int fitWidth, int fitHeight) {
        if (fitWidth <= 0 || fitHeight <= 0) {
            return false;
        }
        int lineHeight = resolveLineHeight(graphics, candidate);
        List<TextLine> lines = splitter.splitLines(graphics, candidate.getResolvedTextSpans(), fitWidth);
        int maxWidth = 0;
        for (TextLine line : lines) {
            maxWidth = Math.max(maxWidth, line.getWidth());
        }
        int contentHeight = lines.size() * lineHeight;
        return maxWidth <= fitWidth && contentHeight <= fitHeight;
    }

    /**
     * 计算候选样式下的统一行高
     *
     * @param graphics  图形上下文
     * @param candidate 候选样式解析结果
     * @return 行高
     */
    private int resolveLineHeight(Graphics2D graphics, ResolvedStyleContext candidate) {
        Integer explicitLineHeight = candidate.getBlockStyle().getLineHeight();
        if (explicitLineHeight != null) {
            return explicitLineHeight;
        }
        int maxHeight = measurer.getFontHeight(graphics, candidate.getBaseFont());
        for (ResolvedTextSpan span : candidate.getResolvedTextSpans()) {
            maxHeight = Math.max(maxHeight, measurer.getFontHeight(graphics, span.getStyle().getFont()));
        }
        return maxHeight;
    }

    /**
     * 自适应字号搜索结果
     *
     * @author biaoy
     * @since 0.4.1
     */
    @Getter
    public static final class FitResult {
        /**
         * 最终样式解析结果
         */
        private final ResolvedStyleContext styleContext;

        /**
         * 最终应用字号
         */
        private final int appliedFontSize;

        /**
         * 是否达到最小字号仍不满足约束
         */
        private final boolean fallback;

        /**
         * 创建搜索结果
         *
         * @param styleContext    最终样式解析结果
         * @param appliedFontSize 最终应用字号
         * @param fallback        是否回退到最小字号
         */
        public FitResult(ResolvedStyleContext styleContext, int appliedFontSize, boolean fallback) {
            this.styleContext = styleContext;
            this.appliedFontSize = appliedFontSize;
            this.fallback = fallback;
        }
    }
}
