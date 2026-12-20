package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientEvents {
    private boolean handPushed = false;
    private float zoomCur = 1f;
    private long zoomLast = System.nanoTime();
    private boolean fbActive = false;
    private double savedGamma = 1.0;

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        Minecraft mc = Minecraft.getInstance();
        while (Visuals.openGui != null && Visuals.openGui.consumeClick()) {
            if (mc.screen == null && mc.player != null) mc.setScreen(new ClickGuiScreen());
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        HudRenderer.render(e.getMatrixStack());
    }

    @SubscribeEvent
    public void onWorld(RenderWorldLastEvent e) {
        handPushed = false; // новый кадр
        ChinaHat.render(e.getMatrixStack(), e.getPartialTicks());
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent e) {
        MatrixStack ms = e.getMatrixStack();
        if (handPushed) { ms.popPose(); handPushed = false; }

        boolean pos = ModuleManager.HAND_POS.anim > 0.01f;
        float swing = e.getSwingProgress();
        boolean sword = ModuleManager.SWORD_ANIM.enabled
                && e.getHand() == Hand.MAIN_HAND
                && swing > 0f
                && ModuleManager.SWORD_MODE.index != 13
                && (ModuleManager.SWORD_ALL.value || e.getItemStack().getItem() instanceof SwordItem);
        if (!pos && !sword) return;

        ms.pushPose();
        handPushed = true;

        if (pos) {
            float a = ModuleManager.HAND_POS.anim;
            ms.translate(ModuleManager.HAND_X.value * a, ModuleManager.HAND_Y.value * a, ModuleManager.HAND_Z.value * a);
            float sc = 1f + (ModuleManager.HAND_SCALE.value - 1f) * a;
            ms.scale(sc, sc, sc);
        }
        if (sword) {
            SwordAnim.apply(ms, swing, ModuleManager.SWORD_STRENGTH.value, ModuleManager.SWORD_MODE.index);
        }
    }

    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier e) {
        long now = System.nanoTime();
        float dt = Math.min((now - zoomLast) / 1_000_000_000f, 0.1f);
        zoomLast = now;
        boolean on = ModuleManager.ZOOM.enabled && Visuals.zoomKey != null && Visuals.zoomKey.isDown()
                && Minecraft.getInstance().screen == null;
        float target = on ? ModuleManager.ZOOM_AMOUNT.value : 1f;
        zoomCur += (target - zoomCur) * (1f - (float) Math.pow(0.0005, dt));
        if (zoomCur > 1.001f) e.setFOV(e.getFOV() / zoomCur);
    }

    @SubscribeEvent
    public void onBlockOverlay(RenderBlockOverlayEvent e) {
        if (!ModuleManager.NO_OVERLAY.enabled) return;
        switch (e.getOverlayType()) {
            case FIRE:  if (ModuleManager.OV_FIRE.value)  e.setCanceled(true); break;
            case WATER: if (ModuleManager.OV_WATER.value) e.setCanceled(true); break;
            case BLOCK: if (ModuleManager.OV_BLOCK.value) e.setCanceled(true); break;
            default: break;
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;

        // Fullbright
        if (ModuleManager.FULLBRIGHT.enabled) {
            if (!fbActive) { savedGamma = mc.options.gamma; fbActive = true; }
            mc.options.gamma = 15.0;
        } else if (fbActive) {
            mc.options.gamma = savedGamma;
            fbActive = false;
        }

        // Time Changer (только на клиенте)
        if (ModuleManager.TIME.enabled && mc.level != null) {
            mc.level.setDayTime((long) ModuleManager.TIME_VALUE.value);
        }
    }

    @SubscribeEvent
    public void onLogout(ClientPlayerNetworkEvent.LoggedOutEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (fbActive && mc.options != null) {
            mc.options.gamma = savedGamma;
            fbActive = false;
        }
    }
}
