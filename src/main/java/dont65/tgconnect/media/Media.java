package dont65.tgconnect.media;

import net.minecraft.resources.Identifier;

import java.util.List;

/** Один снимок или гифка, уже загруженные в текстуры. @author Dont65 */
public final class Media {
    public final int id;
    public final List<Identifier> frames;
    public final long frameMs;
    public final int w, h;
    public final String title;

    Media(int id, List<Identifier> frames, long frameMs, int w, int h, String title) {
        this.id = id;
        this.frames = frames;
        this.frameMs = frameMs;
        this.w = w;
        this.h = h;
        this.title = title;
    }

    public Identifier frame() {
        return frames.get((int) (System.currentTimeMillis() / frameMs % frames.size()));
    }
}
