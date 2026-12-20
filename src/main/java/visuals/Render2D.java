package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.math.MathHelper;

public class Render2D {
    private static final int[][] PAL = {
            {0x7A5CFF, 0xD05CFF}, // Purple
            {0x3C8CFF, 0x5CE1FF}, // Blue
            {0xFF5C9A, 0xFFAA5C}, // Pink
            {0x3CFF8A, 0x5CD0FF}  // Green
    };

    public static void rect(MatrixStack ms, int x, int y, int w, int h, int color) {
        AbstractGui.fill(ms, x, y, x + w, y + h, color);
    }

    public static void rounded(MatrixStack ms, int x, int y, int w, int h, int r, int color) {
        if (r * 2 > Math.min(w, h)) r = Math.min(w, h) / 2;
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            AbstractGui.fill(ms, x + inset, y + i, x + w - inset, y + i + 1, color);
            AbstractGui.fill(ms, x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        AbstractGui.fill(ms, x, y + r, x + w, y + h - r, color);
    }

    public static int alpha(int rgb, float a) {
        int al = (int) (255 * Math.max(0f, Math.min(1f, a)));
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    public static int lerpColor(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    /** Цвет темы (выбирается в ClickGUI → Theme). */
    public static int theme(float offset) {
        int idx = ModuleManager.THEME_MODE.index;
        if (idx >= PAL.length) return rainbow(offset);
        float p = (float) (Math.sin((System.currentTimeMillis() / 900.0) + offset * 6.0) * 0.5 + 0.5);
        return 0xFF000000 | lerpColor(PAL[idx][0], PAL[idx][1], p);
    }

    public static int rainbow(float offset) {
        float h = ((System.currentTimeMillis() / 20f) % 360f) / 360f + offset;
        return 0xFF000000 | MathHelper.hsvToRgb(h - (float) Math.floor(h), 0.65f, 1f);
    }
}
