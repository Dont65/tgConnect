package dont65.tgconnect.media;

import org.jcodec.api.FrameGrab;
import org.jcodec.api.PictureWithMetadata;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.scale.AWTUtil;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Разбирает MP4-гифку на кадры. @author Dont65 */
final class GifDecoder {
    record Animation(List<BufferedImage> frames, long frameMs) {}

    private record Shot(double time, BufferedImage img) {}

    private GifDecoder() {}

    static Animation decode(Path file) throws Exception {
        List<Shot> shots = new ArrayList<>();
        try (var channel = NIOUtils.readableChannel(file.toFile())) {
            FrameGrab grab = FrameGrab.createFrameGrab(channel);
            PictureWithMetadata p;
            while (shots.size() < 120 && (p = grab.getNativeFrameWithMetadata()) != null) {
                shots.add(new Shot(p.getTimestamp(), Images.limit(AWTUtil.toBufferedImage(p.getPicture()), 320)));
            }
        }
        if (shots.isEmpty()) return null;
        shots.sort(Comparator.comparingDouble(Shot::time));
        double span = shots.getLast().time() - shots.getFirst().time();
        long ms = shots.size() > 1 ? Math.max(20, (long) (span * 1000 / (shots.size() - 1))) : 100;
        return new Animation(shots.stream().map(Shot::img).toList(), ms);
    }
}
