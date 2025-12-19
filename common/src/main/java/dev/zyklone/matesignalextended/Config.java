package dev.zyklone.matesignalextended;

import java.util.HashSet;
import java.util.Locale;

public class Config {
    public static final int radius = 10;
    public static final HashSet<String> allow = new HashSet<>();

    public static void recorrect() {
        HashSet<String> copy = new HashSet<>(allow);
        allow.clear();
        for (String s : copy) {
            if (s != null && !s.isBlank())
                allow.add(s.toLowerCase(Locale.ROOT));
        }
    }
}
