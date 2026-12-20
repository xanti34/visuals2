package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int W = 130, HEAD = 20, ROW = 18, GAP = 8, TOP = 24;
    private float open = 0f;
    private long last = System.nanoTime();
    private Setting.Num dragging;
    private int dragX, dragW;

    public ClickGuiScreen() { super(new StringTextComponent("Visuals")); }

    @Override public boolean isPauseScreen() { return false; }

    private int startX() {
        int n = Module.Category.values().length;
        return width / 2 - (n * W + (n - 1) * GAP) / 2;
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int panelHeight(List<Module> mods) {
        int h = HEAD + 4;
        for (Module m : mods) {
            h += ROW;
            if (m.expanded) for (Setting s : m.settings) h += s.height();
        }
        return h;
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        open += (1f - open) * (1f - (float) Math.pow(0.0005, dt));
        float o = Math.min(open, 1f);

        Render2D.rect(ms, 0, 0, width, height, Render2D.alpha(0x000000, 0.45f * o));

        float s = 0.9f + 0.1f * Ease.outBack(o);
        ms.pushPose();
        ms.translate(width / 2f, height / 2f, 0);
        ms.scale(s, s, 1f);
        ms.translate(-width / 2f, -height / 2f, 0);

        walk(ms, mx, my, -1, true, o);

        ms.popPose();
        String hint = "LMB - toggle   |   RMB - settings   |   Right Shift - close";
        font.drawShadow(ms, hint, width / 2f - font.width(hint) / 2f, height - 14, Render2D.alpha(0xA0A0B4, o));
        super.render(ms, mx, my, pt);
    }

    /** Один обход панелей: рисует (draw=true) или обрабатывает клик (draw=false). */
    private boolean walk(MatrixStack ms, int mx, int my, int button, boolean draw, float o) {
        int x = startX();
        int ci = 0;
        for (Module.Category cat : Module.Category.values()) {
            List<Module> mods = ModuleManager.of(cat);
            int ph = panelHeight(mods);
            int accent = Render2D.theme(ci * 0.4f);

            if (draw) {
                Render2D.rounded(ms, x, TOP, W, ph, 4, Render2D.alpha(0x12121C, 0.92f * o));
                Render2D.rounded(ms, x, TOP, W, HEAD, 4, Render2D.alpha(0x1B1B2A, 0.95f * o));
                Render2D.rect(ms, x + 6, TOP + HEAD - 1, W - 12, 1, Render2D.alpha(accent, o));
                font.drawShadow(ms, cat.title, x + W / 2f - font.width(cat.title) / 2f, TOP + 6, Render2D.alpha(0xFFFFFF, o));
            }

            int cy = TOP + HEAD + 2;
            for (Module m : mods) {
                if (draw) {
                    drawModule(ms, m, x, cy, mx, my, accent, o);
                } else if (in(mx, my, x, cy, W, ROW)) {
                    if (button == 0) {
                        if (m.alwaysOn) m.expanded = !m.expanded; else m.toggle();
                    } else if (button == 1 && !m.settings.isEmpty()) {
                        m.expanded = !m.expanded;
                    }
                    return true;
                }
                cy += ROW;

                if (m.expanded) {
                    for (Setting st : m.settings) {
                        int sh = st.height();
                        if (draw) {
                            drawSetting(ms, st, x, cy, sh, accent, o);
                        } else if (in(mx, my, x, cy, W, sh)) {
                            clickSetting(st, mx, x, button);
                            return true;
                        }
                        cy += sh;
                    }
                }
            }
            x += W + GAP;
            ci++;
        }
        return false;
    }

    private void drawModule(MatrixStack ms, Module m, int x, int cy, int mx, int my, int accent, float o) {
        boolean hov = in(mx, my, x, cy, W, ROW);
        if (hov) Render2D.rounded(ms, x + 3, cy, W - 6, ROW - 2, 3, Render2D.alpha(0xFFFFFF, 0.07f * o));
        if (m.anim > 0.01f && !m.alwaysOn)
            Render2D.rounded(ms, x + 3, cy, W - 6, ROW - 2, 3, Render2D.alpha(accent, 0.28f * m.anim * o));

        int tc = Render2D.lerpColor(0x8A8AA0, 0xFFFFFF, m.anim);
        font.drawShadow(ms, m.name, x + 9, cy + 5, Render2D.alpha(tc, o));

        if (!m.alwaysOn) {
            int tx = x + W - 26, ty = cy + 4;
            Render2D.rounded(ms, tx, ty, 16, 8, 4, Render2D.alpha(Render2D.lerpColor(0x30303F, 0x7A5CFF, m.anim), o));
            Render2D.rounded(ms, tx + 1 + (int) (8 * m.anim), ty + 1, 6, 6, 3, Render2D.alpha(0xFFFFFF, o));
        }
        if (!m.settings.isEmpty()) {
            String ar = m.expanded ? "v" : ">";
            font.drawShadow(ms, ar, m.alwaysOn ? x + W - 14 : x + W - 38, cy + 5, Render2D.alpha(0x8A8AA0, o));
        }
    }

    private void drawSetting(MatrixStack ms, Setting st, int x, int cy, int sh, int accent, float o) {
        Render2D.rect(ms, x + 3, cy, W - 6, sh, Render2D.alpha(0x0B0B12, 0.7f * o));
        Render2D.rect(ms, x + 3, cy, 1, sh, Render2D.alpha(accent, o));
        int txt = Render2D.alpha(0xC8C8D8, o);

        if (st instanceof Setting.Bool) {
            Setting.Bool b = (Setting.Bool) st;
            font.drawShadow(ms, b.name, x + 10, cy + 4, txt);
            Render2D.rounded(ms, x + W - 24, cy + 4, 14, 8, 4,
                    Render2D.alpha(b.value ? 0x7A5CFF : 0x30303F, o));
            Render2D.rounded(ms, x + W - 24 + (b.value ? 8 : 1), cy + 5, 5, 6, 2, Render2D.alpha(0xFFFFFF, o));
        } else if (st instanceof Setting.Mode) {
            Setting.Mode md = (Setting.Mode) st;
            font.drawShadow(ms, md.name, x + 10, cy + 4, txt);
            String v = md.get();
            font.drawShadow(ms, v, x + W - 8 - font.width(v), cy + 4, Render2D.alpha(accent, o));
        } else if (st instanceof Setting.Num) {
            Setting.Num n = (Setting.Num) st;
            font.drawShadow(ms, n.name, x + 10, cy + 3, txt);
            String v = n.text();
            font.drawShadow(ms, v, x + W - 8 - font.width(v), cy + 3, Render2D.alpha(accent, o));
            int bw = W - 20;
            Render2D.rect(ms, x + 10, cy + 15, bw, 3, Render2D.alpha(0x30303F, o));
            Render2D.rect(ms, x + 10, cy + 15, (int) (bw * n.t()), 3, Render2D.alpha(accent, o));
            Render2D.rect(ms, x + 10 + (int) (bw * n.t()) - 1, cy + 13, 3, 7, Render2D.alpha(0xFFFFFF, o));
        }
    }

    private void clickSetting(Setting st, int mx, int px, int button) {
        if (st instanceof Setting.Bool) {
            if (button == 0) ((Setting.Bool) st).value ^= true;
        } else if (st instanceof Setting.Mode) {
            if (button == 0) ((Setting.Mode) st).next();
            else if (button == 1) ((Setting.Mode) st).prev();
        } else if (st instanceof Setting.Num) {
            if (button == 0) {
                dragging = (Setting.Num) st;
                dragX = px + 10;
                dragW = W - 20;
                setFromMouse(mx);
            }
        }
    }

    private void setFromMouse(double mx) {
        if (dragging == null) return;
        float t = (float) Math.max(0.0, Math.min(1.0, (mx - dragX) / dragW));
        dragging.set(dragging.min + t * (dragging.max - dragging.min));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (walk(null, (int) mx, (int) my, button, false, 1f)) return true;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { setFromMouse(mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
