package io.github.wkeremtech.sundial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DayTimeTest {
    @Test
    void readsTheClock() {
        assertEquals("06:00", new DayTime(0).clock());
        assertEquals("12:00", new DayTime(6000).clock());
        assertEquals("00:00", new DayTime(18000).clock());
        assertEquals("05:59", new DayTime(23999).clock());
        assertEquals(1, new DayTime(23999).day());
        assertEquals(2, new DayTime(24000).day());
    }

    @Test
    void bedtimeDependsOnTheWeather() {
        assertFalse(new DayTime(12541).canSleep(false, false));
        assertTrue(new DayTime(12542).canSleep(false, false));
        assertTrue(new DayTime(12010).canSleep(true, false));
        assertTrue(new DayTime(1000).canSleep(false, true));
        assertFalse(new DayTime(23460).canSleep(false, false));
    }

    @Test
    void countsDown() {
        assertEquals(542, new DayTime(12000).untilBed(false));
        assertEquals(0, new DayTime(13000).untilBed(false));
        assertEquals(12542 + 100, new DayTime(23900).untilBed(false), "early morning waits for the next evening");
        assertEquals("0:28", DayTime.wait(542));
        assertEquals(6000, new DayTime(18000).untilMorning());
    }

    @Test
    void fullMoonEveryEightDays() {
        assertTrue(new DayTime(18000).fullMoon());
        assertFalse(new DayTime(24000 + 18000).fullMoon());
        assertTrue(new DayTime(8 * 24000 + 18000).fullMoon());
    }
}
