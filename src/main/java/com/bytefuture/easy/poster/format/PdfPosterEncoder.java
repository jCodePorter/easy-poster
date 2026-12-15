package com.bytefuture.easy.poster.format;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.options.PosterOptions;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.image.BufferedImage;
import java.io.OutputStream;

/**
 * PDF 输出编码器，将渲染结果作为栅格图片嵌入单页 PDF
 *
 * @author biaoy
 * @since 0.3.0
 */
public class PdfPosterEncoder implements PosterEncoder {

    /**
     * 每英寸点数，用于像素到 PDF 点（1/72 英寸）的换算
     */
    private static final float POINTS_PER_INCH = 72f;

    @Override
    public OutputFormat format() {
        return OutputFormat.PDF;
    }

    @Override
    public void encode(BufferedImage image, PosterOptions options, OutputStream out) throws Exception {
        if (image == null) {
            throw new PosterException("poster image can not be null");
        }
        if (options == null) {
            throw new PosterException("poster options can not be null");
        }
        float pageWidth = image.getWidth() * POINTS_PER_INCH / options.getDpi();
        float pageHeight = image.getHeight() * POINTS_PER_INCH / options.getDpi();

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(pageWidth, pageHeight));
            document.addPage(page);

            PDImageXObject imageXObject = LosslessFactory.createFromImage(document, image);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.drawImage(imageXObject, 0, 0, pageWidth, pageHeight);
            }
            document.save(out);
        }
    }
}
