package dont65.tgconnect.media;

import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Обработка картинок. @author Dont65 */
final class Images {
    private Images() {}

    static BufferedImage readWebp(byte[] data) throws IOException {
        ImageReader reader = new WebPImageReaderSpi().createReaderInstance(null);
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            reader.setInput(in);
            return reader.read(0);
        } finally {
            reader.dispose();
        }
    }

    // уменьшаем крупные картинки и переводим в формат с прозрачностью
    static BufferedImage limit(BufferedImage src, int max) {
        double k = Math.min(1, (double) max / Math.max(src.getWidth(), src.getHeight()));
        int w = Math.max(1, (int) (src.getWidth() * k)), h = Math.max(1, (int) (src.getHeight() * k));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
            java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    // прозрачность в углах, чтобы само фото было скруглённым
    static void roundCorners(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        double r = Math.min(w, h) * 0.05;
        int n = (int) Math.ceil(r);
        for (int y = 0; y < n && y < h; y++) {
            for (int x = 0; x < n && x < w; x++) {
                double cover = Math.clamp(r - Math.hypot(r - x - 0.5, r - y - 0.5) + 0.5, 0, 1);
                if (cover >= 1) continue;
                for (int px : new int[]{x, w - 1 - x}) {
                    for (int py : new int[]{y, h - 1 - y}) {
                        int argb = img.getRGB(px, py);
                        int a = (int) ((argb >>> 24) * cover);
                        img.setRGB(px, py, (a << 24) | (argb & 0xFFFFFF));
                    }
                }
            }
        }
    }
}
