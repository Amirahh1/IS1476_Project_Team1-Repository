package tests;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class AIRegistrationWindowAndConflictTests {

    static class TimeSlot {
        final String day;
        final LocalTime start;
        final LocalTime end;

        TimeSlot(String day, LocalTime start, LocalTime end) {
            this.day = day;
            this.start = start;
            this.end = end;
        }

        boolean conflictsWith(TimeSlot other) {
            if (!this.day.equalsIgnoreCase(other.day)) {
                return false;
            }
            return this.start.isBefore(other.end) && other.start.isBefore(this.end);
        }
    }

    static boolean canRegister(int enrolled, int capacity, TimeSlot existing, TimeSlot candidate,
                               LocalDate currentDate, LocalDate addDeadline) {
        if (capacity <= 0 || enrolled >= capacity) {
            return false;
        }
        if (currentDate.isAfter(addDeadline)) {
            return false;
        }
        if (existing != null && existing.conflictsWith(candidate)) {
            return false;
        }
        return true;
    }

    static boolean canDrop(LocalDate currentDate, LocalDate dropStart, LocalDate dropEnd) {
        return !currentDate.isBefore(dropStart) && !currentDate.isAfter(dropEnd);
    }

    @Test
    void ai_R3_capacityChecks_T71_to_T78() {
        TimeSlot slot = new TimeSlot("MON", LocalTime.of(10, 0), LocalTime.of(11, 20));
        LocalDate validDate = LocalDate.of(2026, 9, 1);
        LocalDate deadline = LocalDate.of(2026, 9, 10);

        assertTrue(canRegister(0, 30, null, slot, validDate, deadline));
        assertTrue(canRegister(29, 30, null, slot, validDate, deadline));
        assertFalse(canRegister(30, 30, null, slot, validDate, deadline));
        assertFalse(canRegister(0, 0, null, slot, validDate, deadline));
    }

    @Test
    void ai_R4_timetableConflictChecks_T83_to_T90() {
        TimeSlot existing = new TimeSlot("MON", LocalTime.of(10, 0), LocalTime.of(11, 20));
        TimeSlot overlapping = new TimeSlot("MON", LocalTime.of(9, 30), LocalTime.of(10, 50));
        TimeSlot adjacent = new TimeSlot("MON", LocalTime.of(11, 20), LocalTime.of(12, 40));
        LocalDate validDate = LocalDate.of(2026, 9, 1);
        LocalDate deadline = LocalDate.of(2026, 9, 10);

        assertFalse(canRegister(10, 30, existing, overlapping, validDate, deadline));
        assertTrue(canRegister(10, 30, existing, adjacent, validDate, deadline));
    }

    @Test
    void ai_R5_registrationAndDropWindows_T91_to_T105() {
        LocalDate addDeadline = LocalDate.of(2026, 9, 10);
        LocalDate dropStart = LocalDate.of(2026, 9, 12);
        LocalDate dropEnd = LocalDate.of(2026, 9, 20);

        assertTrue(canRegister(5, 30, null, null, LocalDate.of(2026, 9, 10), addDeadline));
        assertFalse(canRegister(5, 30, null, null, LocalDate.of(2026, 9, 11), addDeadline));
        assertTrue(canDrop(LocalDate.of(2026, 9, 12), dropStart, dropEnd));
        assertTrue(canDrop(LocalDate.of(2026, 9, 15), dropStart, dropEnd));
        assertFalse(canDrop(LocalDate.of(2026, 9, 21), dropStart, dropEnd));
    }
}
