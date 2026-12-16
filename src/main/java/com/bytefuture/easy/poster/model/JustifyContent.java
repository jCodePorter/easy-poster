package com.bytefuture.easy.poster.model;

/**
 * Flex 主轴对齐方式
 *
 * @author biaoy
 * @since 0.4.0
 */
public enum JustifyContent {
    /**
     * 主轴起始位置对齐
     */
    START {
        @Override
        public int leading(int remaining, int count) {
            return 0;
        }

        @Override
        public int gapExtra(int remaining, int index, int count) {
            return 0;
        }
    },

    /**
     * 主轴居中对齐
     */
    CENTER {
        @Override
        public int leading(int remaining, int count) {
            return count <= 0 ? 0 : remaining / 2;
        }

        @Override
        public int gapExtra(int remaining, int index, int count) {
            return 0;
        }
    },

    /**
     * 主轴末尾对齐
     */
    END {
        @Override
        public int leading(int remaining, int count) {
            return count <= 0 ? 0 : remaining;
        }

        @Override
        public int gapExtra(int remaining, int index, int count) {
            return 0;
        }
    },

    /**
     * 两端对齐，首尾元素贴近两端
     */
    SPACE_BETWEEN {
        @Override
        public int leading(int remaining, int count) {
            return 0;
        }

        @Override
        public int gapExtra(int remaining, int index, int count) {
            if (count <= 1) {
                return 0;
            }
            // 剩余空间均分到相邻元素间隔，余数依次补给靠前的间隔
            int base = remaining / (count - 1);
            int remainder = remaining % (count - 1);
            return base + (index < remainder ? 1 : 0);
        }
    },

    /**
     * 每项两侧环绕等距空白
     */
    SPACE_AROUND {
        @Override
        public int leading(int remaining, int count) {
            if (count <= 0) {
                return 0;
            }
            if (count == 1) {
                return remaining / 2;
            }
            int base = remaining / (2 * count);
            return base + (remaining % (2 * count) > 0 ? 1 : 0);
        }

        @Override
        public int gapExtra(int remaining, int index, int count) {
            if (count <= 1) {
                return 0;
            }
            int slots = 2 * count;
            // 将剩余空间切分为 2 * count 个空白槽位，元素两侧各占相邻两个槽位之和
            int base = remaining / slots;
            int remainder = remaining % slots;
            int leftHalf = base + ((index * 2 + 1) < remainder ? 1 : 0);
            int rightHalf = base + ((index * 2 + 2) < remainder ? 1 : 0);
            return leftHalf + rightHalf;
        }
    },

    /**
     * 每项之间及两端均匀分布空白
     */
    SPACE_EVENLY {
        @Override
        public int leading(int remaining, int count) {
            // 将剩余空间切分为 count + 1 个等宽空白槽位，首尾各占一个
            int slots = count + 1;
            int base = remaining / slots;
            int remainder = remaining % slots;
            return base + (remainder > 0 ? 1 : 0);
        }

        @Override
        public int gapExtra(int remaining, int index, int count) {
            int slots = count + 1;
            int base = remaining / slots;
            int remainder = remaining % slots;
            return base + ((index + 1) < remainder ? 1 : 0);
        }
    };

    /**
     * 计算主轴起始留白
     *
     * @param remaining 可分配剩余空间
     * @param count     当前主轴线上元素数量
     * @return 起始留白
     */
    public abstract int leading(int remaining, int count);

    /**
     * 计算指定间隔处额外增加的间距
     *
     * @param remaining 可分配剩余空间
     * @param index     间隔下标，表示第 index 项与第 index+1 项之间
     * @param count     当前主轴线上元素数量
     * @return 额外间距
     */
    public abstract int gapExtra(int remaining, int index, int count);
}
