package com.bytefuture.easy.poster.model;

/**
 * 四角圆角半径
 *
 * @author biaoy
 * @since 2026/06/02
 */
public class CornerRadius {

    private final int topLeft;
    private final int topRight;
    private final int bottomRight;
    private final int bottomLeft;

    private CornerRadius(int topLeft, int topRight, int bottomRight, int bottomLeft) {
        this.topLeft = topLeft;
        this.topRight = topRight;
        this.bottomRight = bottomRight;
        this.bottomLeft = bottomLeft;
    }

    public static CornerRadius of(int all) {
        return new CornerRadius(all, all, all, all);
    }

    public static CornerRadius of(int topLeft, int topRight, int bottomRight, int bottomLeft) {
        return new CornerRadius(topLeft, topRight, bottomRight, bottomLeft);
    }

    public int getTopLeft() {
        return topLeft;
    }

    public int getTopRight() {
        return topRight;
    }

    public int getBottomRight() {
        return bottomRight;
    }

    public int getBottomLeft() {
        return bottomLeft;
    }
}