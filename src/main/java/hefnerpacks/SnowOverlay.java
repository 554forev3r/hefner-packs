package hefnerpacks;

import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnowOverlay {
    private final List<Flake> flakes = new ArrayList<>();
    private final Random rnd = new Random();
    private int lastW = -1, lastH = -1;

    public void render(DrawContext ctx, int x, int y, int w, int h, int intensity, float delta) {
        if (intensity <= 0 || w <= 0 || h <= 0) return;

        if (w != lastW || h != lastH || flakes.isEmpty()) {
            flakes.clear();
            for (int i = 0; i < 80; i++) {
                flakes.add(new Flake(
                        x + rnd.nextFloat() * w,
                        y + rnd.nextFloat() * h,
                        0.35f + rnd.nextFloat() * 0.9f,
                        (rnd.nextFloat() - 0.5f) * 0.35f,
                        1 + rnd.nextInt(2)
                ));
            }
            lastW = w;
            lastH = h;
        }

        int active = Math.max(1, (flakes.size() * intensity) / 100);
        float step = Math.min(delta, 2.0f);
        for (int i = 0; i < active; i++) {
            Flake f = flakes.get(i);
            f.y += f.vy * step;
            f.x += f.vx * step;
            if (f.y > y + h) {
                f.y = y + 1;
                f.x = x + rnd.nextFloat() * w;
            }
            if (f.x < x) f.x = x + w - 1;
            if (f.x > x + w) f.x = x + 1;
            ctx.fill((int) f.x, (int) f.y, (int) f.x + f.size, (int) f.y + f.size, 0xB8FFFFFF);
        }
    }

    private static class Flake {
        float x, y, vy, vx;
        int size;
        Flake(float x, float y, float vy, float vx, int size) {
            this.x = x; this.y = y; this.vy = vy; this.vx = vx; this.size = size;
        }
    }
}
