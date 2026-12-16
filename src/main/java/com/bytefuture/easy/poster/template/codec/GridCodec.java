package com.bytefuture.easy.poster.template.codec;

import com.bytefuture.easy.poster.element.IElement;
import com.bytefuture.easy.poster.element.advance.GridContainer;
import com.bytefuture.easy.poster.exception.TemplateException;
import com.bytefuture.easy.poster.model.ItemAlign;
import com.bytefuture.easy.poster.template.ElementNode;

/**
 * Grid 容器元素编解码器
 *
 * @author biaoy
 * @since 0.4.0
 */
public class GridCodec extends ContainerCodec {

    /**
     * Grid 容器专属字段
     */
    private static final String[] GRID_KEYS = {
            "columns", "rows", "cellWidth", "cellHeight", "gap", "horizontalAlign", "verticalAlign"
    };

    @Override
    public String type() {
        return "grid";
    }

    @Override
    public IElement decode(ElementNode node, DecodeContext context) {
        String path = context.getPath();
        ElementSupport.checkKeys(node, context, keysWith(GRID_KEYS));

        int width = requiredPositiveInt(node, "width", path);
        int height = requiredPositiveInt(node, "height", path);
        GridContainer container = GridContainer.of(width, height);
        applyContainer(container, node, context, width, height);

        Integer columns = optionalPositiveInt(node, "columns", path);
        Integer rows = optionalPositiveInt(node, "rows", path);
        Integer cellWidth = optionalPositiveInt(node, "cellWidth", path);
        Integer cellHeight = optionalPositiveInt(node, "cellHeight", path);

        // 列/行模式与固定单元格模式互斥，且必须二选一
        boolean hasGridMode = columns != null || rows != null;
        boolean hasCellMode = cellWidth != null || cellHeight != null;
        if (hasGridMode && hasCellMode) {
            throw new TemplateException(path + ".columns",
                    "columns/rows can not be used with cellWidth/cellHeight");
        }
        if (!hasGridMode && !hasCellMode) {
            throw new TemplateException(path + ".columns", "columns, rows, cellWidth or cellHeight is required");
        }
        // 固定单元格模式下宽高必须同时提供
        if (hasCellMode) {
            if (cellWidth == null) {
                throw new TemplateException(path + ".cellWidth", "cellWidth is required when cellHeight is set");
            }
            if (cellHeight == null) {
                throw new TemplateException(path + ".cellHeight", "cellHeight is required when cellWidth is set");
            }
        }
        if (columns != null) {
            container.setColumns(columns);
        }
        if (rows != null) {
            container.setRows(rows);
        }
        if (cellWidth != null) {
            container.setCellWidth(cellWidth);
        }
        if (cellHeight != null) {
            container.setCellHeight(cellHeight);
        }

        Integer gap = ElementSupport.optionalInt(node, "gap", path);
        if (gap != null) {
            if (gap < 0) {
                throw new TemplateException(path + ".gap", "gap can not be negative");
            }
            container.setGap(gap);
        }
        ItemAlign horizontalAlign = ElementSupport.optionalEnum(
                ItemAlign.class, node, "horizontalAlign", path);
        if (horizontalAlign != null) {
            container.setHorizontalAlign(horizontalAlign);
        }
        ItemAlign verticalAlign = ElementSupport.optionalEnum(ItemAlign.class, node, "verticalAlign", path);
        if (verticalAlign != null) {
            container.setVerticalAlign(verticalAlign);
        }
        decodeChildren(container, node, context);
        return container;
    }
}
