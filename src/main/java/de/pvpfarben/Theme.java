package de.pvpfarben;

public enum Theme {
    SAKURA("Sakura", 0xF0401F2E, 0xFFFFB7C5),
    AQUA("Aqua", 0xF0082A30, 0xFF4DF0E0),
    PINK("Pink", 0xF0330A24, 0xFFFF4FB0),
    BLAU("Blau", 0xF00B1638, 0xFF5B8CFF);

    public final String label;
    public final int background;
    public final int accent;

    Theme(String label, int background, int accent) {
        this.label = label;
        this.background = background;
        this.accent = accent;
    }

    public static Theme current() {
        return values()[Math.floorMod(Config.INSTANCE.theme, values().length)];
    }
}
