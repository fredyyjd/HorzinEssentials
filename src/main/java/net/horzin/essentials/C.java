package net.horzin.essentials;

/** Horzin colour palette — hex chat codes via §x */
public final class C {

    // ── palette ──────────────────────────────────────────────
    public static final String GOLD   = hex("#F5A623"); // horzin gold
    public static final String WHITE  = hex("#FFFFFF");
    public static final String GRAY   = hex("#A8A8A8");
    public static final String RED    = hex("#FF5555");
    public static final String GREEN  = hex("#55FF7F");
    public static final String AQUA   = hex("#4FC3F7");
    public static final String NAME   = hex("#FFD700"); // player names

    // ── components ───────────────────────────────────────────
    public static final String PREFIX = GOLD + "✦ Horzin " + GRAY + "» " + WHITE;

    private C() {}

    public static String hex(String hex) {
        // converts #RRGGBB → §x§R§R§G§G§B§B
        hex = hex.replace("#", "");
        StringBuilder sb = new StringBuilder("§x");
        for (char c : hex.toCharArray()) sb.append('§').append(c);
        return sb.toString();
    }
}
