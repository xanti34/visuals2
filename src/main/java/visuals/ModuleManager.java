package visuals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ModuleManager {
    // ---------- RENDER ----------
    public static final Module CHINA_HAT = new Module("China Hat", Module.Category.RENDER, true);
    public static final Setting.Mode HAT_COLOR  = new Setting.Mode("Color", "Rainbow", "Theme", "White");
    public static final Setting.Num  HAT_RADIUS = new Setting.Num("Radius", 0.55f, 0.3f, 1.0f, 0.05f);
    public static final Setting.Num  HAT_HEIGHT = new Setting.Num("Height", 0.3f, 0.1f, 0.8f, 0.05f);

    public static final Module SWORD_ANIM = new Module("Sword Animation", Module.Category.RENDER, true);
    public static final Setting.Mode SWORD_MODE = new Setting.Mode("Mode",
            "Smooth", "Slash", "Stab", "Chop", "Spin", "Flip", "Wave",
            "Block", "Swank", "Drop", "Shake", "Spiral", "Whip", "Vanilla");
    public static final Setting.Num  SWORD_STRENGTH = new Setting.Num("Strength", 1.0f, 0.5f, 2.0f, 0.1f);
    public static final Setting.Bool SWORD_ALL = new Setting.Bool("All items", false);

    public static final Module HAND_POS = new Module("Hand Position", Module.Category.RENDER, false);
    public static final Setting.Num HAND_X = new Setting.Num("X", 0f, -1f, 1f, 0.05f);
    public static final Setting.Num HAND_Y = new Setting.Num("Y", 0f, -1f, 1f, 0.05f);
    public static final Setting.Num HAND_Z = new Setting.Num("Z", 0f, -1f, 1f, 0.05f);
    public static final Setting.Num HAND_SCALE = new Setting.Num("Scale", 1f, 0.5f, 1.5f, 0.05f);

    public static final Module NO_OVERLAY = new Module("No Overlays", Module.Category.RENDER, false);
    public static final Setting.Bool OV_FIRE  = new Setting.Bool("Fire", true);
    public static final Setting.Bool OV_WATER = new Setting.Bool("Water", true);
    public static final Setting.Bool OV_BLOCK = new Setting.Bool("In wall", false);

    // ---------- WORLD ----------
    public static final Module FULLBRIGHT = new Module("Fullbright", Module.Category.WORLD, false);

    public static final Module ZOOM = new Module("Zoom (hold C)", Module.Category.WORLD, true);
    public static final Setting.Num ZOOM_AMOUNT = new Setting.Num("Amount", 4f, 1.5f, 10f, 0.5f);

    public static final Module TIME = new Module("Time Changer", Module.Category.WORLD, false);
    public static final Setting.Num TIME_VALUE = new Setting.Num("Time", 6000f, 0f, 24000f, 500f);

    // ---------- INTERFACE ----------
    public static final Module THEME = new Module("Theme", Module.Category.INTERFACE, true);
    public static final Setting.Mode THEME_MODE = new Setting.Mode("Colors", "Purple", "Blue", "Pink", "Green", "Rainbow");

    public static final Module WATERMARK = new Module("Watermark", Module.Category.INTERFACE, true);
    public static final Module ARRAYLIST = new Module("ArrayList", Module.Category.INTERFACE, true);

    public static final Module INFO = new Module("Info", Module.Category.INTERFACE, true);
    public static final Setting.Bool INFO_COORDS = new Setting.Bool("Coordinates", true);
    public static final Setting.Bool INFO_BPS    = new Setting.Bool("Speed (BPS)", true);
    public static final Setting.Bool INFO_DIR    = new Setting.Bool("Direction", true);

    public static final Module ARMOR   = new Module("Armor HUD", Module.Category.INTERFACE, true);
    public static final Module POTIONS = new Module("Potion HUD", Module.Category.INTERFACE, true);

    public static final List<Module> ALL = Arrays.asList(
            CHINA_HAT, SWORD_ANIM, HAND_POS, NO_OVERLAY,
            FULLBRIGHT, ZOOM, TIME,
            THEME, WATERMARK, ARRAYLIST, INFO, ARMOR, POTIONS);

    static {
        CHINA_HAT.add(HAT_COLOR).add(HAT_RADIUS).add(HAT_HEIGHT);
        SWORD_ANIM.add(SWORD_MODE).add(SWORD_STRENGTH).add(SWORD_ALL);
        HAND_POS.add(HAND_X).add(HAND_Y).add(HAND_Z).add(HAND_SCALE);
        NO_OVERLAY.add(OV_FIRE).add(OV_WATER).add(OV_BLOCK);
        ZOOM.add(ZOOM_AMOUNT);
        TIME.add(TIME_VALUE);
        THEME.add(THEME_MODE).always();
        INFO.add(INFO_COORDS).add(INFO_BPS).add(INFO_DIR);
    }

    public static List<Module> of(Module.Category c) {
        List<Module> l = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) l.add(m);
        return l;
    }

    /** Подпись справа от названия в ArrayList. */
    public static String suffix(Module m) {
        if (m == SWORD_ANIM) return SWORD_MODE.get();
        if (m == CHINA_HAT) return HAT_COLOR.get();
        return null;
    }
}
