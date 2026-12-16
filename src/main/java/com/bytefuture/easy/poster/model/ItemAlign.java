package com.bytefuture.easy.poster.model;

/**
 * 交叉轴或单元格对齐方式
 *
 * @author biaoy
 * @since 0.4.0
 */
public enum ItemAlign {
    /**
     * 起始位置对齐
     */
    START,

    /**
     * 居中对齐
     */
    CENTER,

    /**
     * 末尾对齐
     */
    END;

    /**
     * 计算在可用空间内的对齐偏移
     *
     * @param available 可用空间
     * @param actual    实际尺寸
     * @return 对齐偏移，向下取整
     */
    public int offset(int available, int actual) {
        int remaining = available - actual;
        if (remaining <= 0) {
            // 空间不足时不做偏移，避免元素被反向挤压
            return 0;
        }
        switch (this) {
            case CENTER:
                return remaining / 2;
            case END:
                return remaining;
            case START:
            default:
                return 0;
        }
    }
}
