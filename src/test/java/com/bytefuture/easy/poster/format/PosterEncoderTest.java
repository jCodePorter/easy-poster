package com.bytefuture.easy.poster.format;

import com.bytefuture.easy.poster.exception.PosterException;
import com.bytefuture.easy.poster.options.PosterOptions;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 输出编码器功能测试
 *
 * @author biaoy
 * @since 0.3.0
 */
public class PosterEncoderTest {

    private final PosterOptions options = PosterOptions.builder().size(960, 480).dpi(96).build();

    @Test
    public void testOutputFormatOf() {
        assertEquals(OutputFormat.PNG, OutputFormat.of("png"));
        assertEquals(OutputFormat.JPG, OutputFormat.of("JPG"));
        assertEquals(OutputFormat.JPEG, OutputFormat.of("jpeg"));
        assertEquals(OutputFormat.PDF, OutputFormat.of("Pdf"));
    }

    @Test
    public void testOutputFormatUnsupported() {
        try {
            OutputFormat.of("gif");
            fail("expected PosterException");
        } catch (PosterException e) {
            assertTrue(e.getMessage().contains("unsupported output format"));
        }
    }

    @Test
    public void testPngSignature() throws Exception {
        byte[] bytes = encode(new ImagePosterEncoder(OutputFormat.PNG));
        assertTrue(isPng(bytes));
    }

    @Test
    public void testJpgSignature() throws Exception {
        byte[] bytes = encode(new ImagePosterEncoder(OutputFormat.JPG));
        assertTrue(isJpeg(bytes));
    }

    @Test
    public void testJpegFlattensTransparentPixelsToWhite() throws Exception {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new ImagePosterEncoder(OutputFormat.JPEG).encode(image, options, output);

        BufferedImage decoded = javax.imageio.ImageIO.read(new ByteArrayInputStream(output.toByteArray()));
        int rgb = decoded.getRGB(5, 5);
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        assertTrue(red > 240 && green > 240 && blue > 240);
    }

    @Test
    public void testPdfHeaderAndPageSize() throws Exception {
        byte[] bytes = encode(new PdfPosterEncoder());
        assertTrue(bytes.length > 4);
        assertEquals('%', bytes[0]);
        assertEquals('P', bytes[1]);
        assertEquals('D', bytes[2]);
        assertEquals('F', bytes[3]);

        try (PDDocument document = PDDocument.load(bytes)) {
            assertEquals(1, document.getNumberOfPages());
            PDPage page = document.getPage(0);
            float expectedWidth = 960 * 72f / 96;
            float expectedHeight = 480 * 72f / 96;
            assertEquals(expectedWidth, page.getMediaBox().getWidth(), 0.5f);
            assertEquals(expectedHeight, page.getMediaBox().getHeight(), 0.5f);
        }
    }

    private byte[] encode(PosterEncoder encoder) throws Exception {
        BufferedImage image = new BufferedImage(960, 480, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.BLUE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
        } finally {
            g.dispose();
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        encoder.encode(image, options, output);
        return output.toByteArray();
    }

    private boolean isPng(byte[] bytes) {
        return bytes.length > 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 'P'
                && bytes[2] == 'N'
                && bytes[3] == 'G';
    }

    private boolean isJpeg(byte[] bytes) {
        return bytes.length > 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }
}
