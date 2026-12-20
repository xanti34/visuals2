package visuals;

import java.util.Locale;

public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }
    public abstract int height();

    public static class Bool extends Setting {
        public boolean value;
        public Bool(String name, boolean def) { super(name); this.value = def; }
        @Override public int height() { return 16; }
    }

    public static class Mode extends Setting {
        public final String[] modes;
        public int index = 0;
        public Mode(String name, String... modes) { super(name); this.modes = modes; }
        public String get() { return modes[index]; }
        public void next() { index = (index + 1) % modes.length; }
        public void prev() { index = (index - 1 + modes.length) % modes.length; }
        @Override public int height() { return 16; }
    }

    public static class Num extends Setting {
        public float value;
        public final float min, max, step;
        public Num(String name, float def, float min, float max, float step) {
            super(name);
            this.min = min; this.max = max; this.step = step; this.value = def;
        }
        public void set(float v) {
            v = min + Math.round((v - min) / step) * step;
            value = Math.max(min, Math.min(max, v));
        }
        public float t() { return (value - min) / (max - min); }
        public String text() {
            if (step >= 1f) return String.valueOf((int) value);
            return String.format(Locale.ROOT, step >= 0.1f ? "%.1f" : "%.2f", value);
        }
        @Override public int height() { return 22; }
    }
}
