package dev.rime.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Key name <-> GLFW key code. The codes are GLFW's own constants (glfw3.h), not game data. */
public final class KeyNames {
    private static final Map<String, Integer> NAMED = new HashMap<>();
    static {
        NAMED.put("SPACE", 32);
        NAMED.put("GRAVE", 96);
        NAMED.put("ESCAPE", 256);
        NAMED.put("ENTER", 257);
        NAMED.put("TAB", 258);
        NAMED.put("BACKSPACE", 259);
        NAMED.put("INSERT", 260);
        NAMED.put("DELETE", 261);
        NAMED.put("RIGHT", 262);
        NAMED.put("LEFT", 263);
        NAMED.put("DOWN", 264);
        NAMED.put("UP", 265);
        NAMED.put("HOME", 268);
        NAMED.put("END", 269);
        NAMED.put("LSHIFT", 340);
        NAMED.put("LCTRL", 341);
        NAMED.put("LALT", 342);
        NAMED.put("RSHIFT", 344);
        NAMED.put("RCTRL", 345);
        NAMED.put("RALT", 346);
    }

    private KeyNames() {}

    /** @return GLFW code, -1 for "none"/unbound, -2 if the name is not understood. */
    public static int parse(String s) {
        if (s == null) return -2;
        String k = s.trim().toUpperCase(Locale.ROOT);
        if (k.isEmpty()) return -2;
        if (k.equals("NONE") || k.equals("UNBOUND")) return -1;
        if (k.length() == 1) {
            char c = k.charAt(0);
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) return c; // GLFW uses ASCII for these
            return -2;
        }
        if (k.charAt(0) == 'F' && k.length() <= 3) {
            try {
                int n = Integer.parseInt(k.substring(1));
                if (n >= 1 && n <= 12) return 290 + (n - 1); // GLFW_KEY_F1 = 290
            } catch (NumberFormatException ignored) { }
            return -2;
        }
        Integer v = NAMED.get(k);
        return v == null ? -2 : v;
    }

    public static String name(int code) {
        if (code < 0) return "none";
        if ((code >= 'A' && code <= 'Z') || (code >= '0' && code <= '9')) return String.valueOf((char) code);
        if (code >= 290 && code <= 301) return "F" + (code - 289);
        for (Map.Entry<String, Integer> e : NAMED.entrySet()) if (e.getValue() == code) return e.getKey();
        return "key" + code;
    }
}
