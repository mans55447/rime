package dev.rime.core;

import java.util.Locale;

/** One user-facing option of a module. Values stay valid by construction; text form is used by config and commands. */
public abstract class Setting {
    private final String name;

    protected Setting(String name) { this.name = name; }

    /** No spaces or dots: the name is used as a config key and a command argument. */
    public String name() { return name; }
    public abstract String text();
    /** @return true if the text was valid and applied. */
    public abstract boolean parse(String s);

    public static final class Toggle extends Setting {
        private boolean value;

        public Toggle(String name, boolean initial) { super(name); this.value = initial; }
        public boolean get() { return value; }
        public void set(boolean v) { value = v; }
        @Override public String text() { return Boolean.toString(value); }

        @Override public boolean parse(String s) {
            if (s == null) return false;
            switch (s.trim().toLowerCase(Locale.ROOT)) {
                case "true": case "on": case "1": value = true; return true;
                case "false": case "off": case "0": value = false; return true;
                default: return false;
            }
        }
    }

    /** Clamped number; NaN and infinities are rejected, not stored. */
    public static final class Num extends Setting {
        private final double min, max;
        private double value;

        public Num(String name, double initial, double min, double max) {
            super(name);
            if (!(min <= max)) throw new IllegalArgumentException("min > max");
            this.min = min;
            this.max = max;
            this.value = Math.max(min, Math.min(max, initial));
        }

        public double get() { return value; }
        public int getInt() { return (int) Math.round(value); }
        public double min() { return min; }
        public double max() { return max; }
        @Override public String text() { return Double.toString(value); }

        @Override public boolean parse(String s) {
            if (s == null) return false;
            try {
                double v = Double.parseDouble(s.trim());
                if (Double.isNaN(v) || Double.isInfinite(v)) return false;
                value = Math.max(min, Math.min(max, v));
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }
}
