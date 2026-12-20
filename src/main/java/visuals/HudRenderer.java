package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HudRenderer {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static float bps = 0f;

    public static void render(MatrixStack ms) {
        for (Module m : ModuleManager.ALL) m.update();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        FontRenderer f = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        watermark(ms, mc, f);
        arrayList(ms, f, sw);
        info(ms, mc, f, sh);
        potions(ms, mc, f, sh);
        armor(ms, mc, f, sw, sh);
    }

    private static void watermark(MatrixStack ms, Minecraft mc, FontRenderer f) {
        Module m = ModuleManager.WATERMARK;
        if (m.anim < 0.01f) return;
        float e = Ease.outCubic(m.anim);

        String brand = "Visuals";
        String rest = "  |  " + mc.player.getName().getString() + "  |  " + LocalTime.now().format(TIME);
        int w = f.width(brand) + f.width(rest) + 12;
        int x = (int) (5 - (1f - e) * (w + 10));
        int y = 5;

        Render2D.rounded(ms, x, y, w, 16, 3, Render2D.alpha(0x12121C, 0.82f * e));
        Render2D.rect(ms, x + 3, y + 15, w - 6, 1, Render2D.theme(0f));

        int cx = x + 6;
        for (int i = 0; i < brand.length(); i++) {
            String c = String.valueOf(brand.charAt(i));
            f.drawShadow(ms, c, cx, y + 4, Render2D.theme(i * 0.12f));
            cx += f.width(c);
        }
        f.drawShadow(ms, rest, cx, y + 4, 0xFFB8B8C8);
    }

    private static void arrayList(MatrixStack ms, FontRenderer f, int sw) {
        Module hud = ModuleManager.ARRAYLIST;
        if (hud.anim < 0.01f) return;

        List<Module> list = new ArrayList<>();
        for (Module m : ModuleManager.ALL) if (!m.alwaysOn && (m.enabled || m.anim > 0.01f)) list.add(m);
        list.sort(Comparator.comparingInt((Module m) -> width(f, m)).reversed());

        int y = 5, i = 0;
        for (Module m : list) {
            float e = Ease.outCubic(m.anim) * hud.anim;
            String suf = ModuleManager.suffix(m);
            int w = width(f, m) + 8;
            int x = (int) (sw - 4 - w * e);
            int col = Render2D.theme(i * 0.15f);
            Render2D.rounded(ms, x, y, w, 12, 2, Render2D.alpha(0x12121C, 0.8f * e));
            Render2D.rect(ms, x + w - 1, y + 2, 1, 8, Render2D.alpha(col, e));
            f.drawShadow(ms, m.name, x + 4, y + 2, Render2D.alpha(col, e));
            if (suf != null)
                f.drawShadow(ms, suf, x + 4 + f.width(m.name) + 4, y + 2, Render2D.alpha(0xA0A0B4, e));
            y += (int) (14 * Math.min(m.anim * hud.anim, 1f));
            i++;
        }
    }

    private static int width(FontRenderer f, Module m) {
        String suf = ModuleManager.suffix(m);
        return f.width(m.name) + (suf == null ? 0 : f.width(suf) + 4);
    }

    private static void info(MatrixStack ms, Minecraft mc, FontRenderer f, int sh) {
        Module m = ModuleManager.INFO;
        if (m.anim < 0.01f) return;
        float e = Ease.outCubic(m.anim);

        List<String> lines = new ArrayList<>();
        if (ModuleManager.INFO_COORDS.value)
            lines.add(String.format(Locale.ROOT, "XYZ: %d  %d  %d", (int) Math.floor(mc.player.getX()),
                    (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ())));
        if (ModuleManager.INFO_BPS.value) {
            double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
            bps += ((float) (Math.sqrt(dx * dx + dz * dz) * 20.0) - bps) * 0.1f;
            lines.add(String.format(Locale.ROOT, "Speed: %.1f b/s", bps));
        }
        if (ModuleManager.INFO_DIR.value) {
            String d = mc.player.getDirection().getName();
            lines.add("Facing: " + d.substring(0, 1).toUpperCase(Locale.ROOT) + d.substring(1));
        }
        if (lines.isEmpty()) return;

        int w = 0;
        for (String s : lines) w = Math.max(w, f.width(s));
        w += 10;
        int h = lines.size() * 11 + 5;
        int x = (int) (5 - (1f - e) * (w + 10));
        int y = sh - h - 5;
        Render2D.rounded(ms, x, y, w, h, 3, Render2D.alpha(0x12121C, 0.82f * e));
        Render2D.rect(ms, x, y + 3, 1, h - 6, Render2D.theme(0.3f));
        int ty = y + 4;
        for (String s : lines) {
            f.drawShadow(ms, s, x + 5, ty, 0xFFE0E0F0);
            ty += 11;
        }
    }

    private static void potions(MatrixStack ms, Minecraft mc, FontRenderer f, int sh) {
        Module m = ModuleManager.POTIONS;
        if (m.anim < 0.01f) return;
        Collection<EffectInstance> effs = mc.player.getActiveEffects();
        if (effs.isEmpty()) return;
        float e = Ease.outCubic(m.anim);

        int y = sh / 2 - effs.size() * 7;
        for (EffectInstance ef : effs) {
            String name = ef.getEffect().getDisplayName().getString() + " " + (ef.getAmplifier() + 1);
            int sec = ef.getDuration() / 20;
            String time = ef.getDuration() > 32000 ? "**" : String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
            int w = f.width(name) + f.width(time) + 18;
            int x = (int) (5 - (1f - e) * (w + 10));
            Render2D.rounded(ms, x, y, w, 13, 3, Render2D.alpha(0x12121C, 0.82f * e));
            Render2D.rect(ms, x, y + 2, 1, 9, 0xFF000000 | ef.getEffect().getColor());
            f.drawShadow(ms, name, x + 5, y + 3, 0xFFE0E0F0);
            f.drawShadow(ms, time, x + w - 5 - f.width(time), y + 3, 0xFFA0A0B4);
            y += 15;
        }
    }

    private static void armor(MatrixStack ms, Minecraft mc, FontRenderer f, int sw, int sh) {
        Module m = ModuleManager.ARMOR;
        if (m.anim < 0.01f) return;
        float e = Ease.outCubic(m.anim);

        int w = 4 * 18 + 6;
        int x = (int) (sw - 4 - w + (1f - e) * (w + 10));
        int y = sh - 26;
        Render2D.rounded(ms, x, y, w, 22, 3, Render2D.alpha(0x12121C, 0.82f * e));
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.inventory.armor.get(3 - i);
            if (st.isEmpty()) continue;
            int ix = x + 4 + i * 18, iy = y + 3;
            mc.getItemRenderer().renderAndDecorateItem(st, ix, iy);
            mc.getItemRenderer().renderGuiItemDecorations(f, st, ix, iy);
        }
    }
}
