package io.github.wkeremtech.sundial;

/** What the game's tick counter means. A day has 24000 ticks and starts at six in the morning. */
public record DayTime(long ticks) {
    public static final int DAY = 24000;
    private static final int BED_CLEAR = 12542;
    private static final int UP_CLEAR = 23460;
    private static final int BED_RAIN = 12010;
    private static final int UP_RAIN = 23992;

    public int time() {
        return (int) Math.floorMod(ticks, DAY);
    }

    /** The first day is day 1. */
    public long day() {
        return Math.floorDiv(ticks, DAY) + 1;
    }

    public String clock() {
        int minutes = (time() * 60 / 1000 + 6 * 60) % (24 * 60);
        return "%02d:%02d".formatted(minutes / 60, minutes % 60);
    }

    public boolean canSleep(boolean rain, boolean thunder) {
        return thunder || time() >= (rain ? BED_RAIN : BED_CLEAR) && time() < (rain ? UP_RAIN : UP_CLEAR);
    }

    /** Ticks until beds work, or 0 when they do. */
    public int untilBed(boolean rain) {
        if (canSleep(rain, false)) return 0;
        return Math.floorMod((rain ? BED_RAIN : BED_CLEAR) - time(), DAY);
    }

    public int untilMorning() {
        return DAY - time();
    }

    /** Every eighth night, starting with the first. */
    public boolean fullMoon() {
        return Math.floorMod(day() - 1, 8) == 0;
    }

    /** Minutes and seconds at twenty ticks a second. */
    public static String wait(int ticks) {
        int seconds = (ticks + 19) / 20;
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
