import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ScheduleTests_From_T71_To_T105 {

    static class SectionCapacityRule {
        boolean hasAvailableSeat(int capacity, int enrolledCount) {
            return capacity > 0 && enrolledCount < capacity;
        }
    }

    static class TimetableConflictRule {
        boolean hasConflict(String day1, LocalTime start1, LocalTime end1,
                            String day2, LocalTime start2, LocalTime end2) {
            if (!day1.equalsIgnoreCase(day2)) {
                return false;
            }
            return start1.isBefore(end2) && start2.isBefore(end1);
        }
    }

    static class RegistrationWindowRule {
        private final LocalDate addStart;
        private final LocalDate addEnd;
        private final LocalDate dropStart;
        private final LocalDate dropEnd;

        RegistrationWindowRule(LocalDate addStart, LocalDate addEnd,
                               LocalDate dropStart, LocalDate dropEnd) {
            this.addStart = addStart;
            this.addEnd = addEnd;
            this.dropStart = dropStart;
            this.dropEnd = dropEnd;
        }

        boolean canAdd(LocalDate currentDate) {
            return !currentDate.isBefore(addStart) && !currentDate.isAfter(addEnd);
        }

        boolean canDrop(LocalDate currentDate) {
            return !currentDate.isBefore(dropStart) && !currentDate.isAfter(dropEnd);
        }
    }

    private SectionCapacityRule capacityRule;
    private TimetableConflictRule conflictRule;
    private RegistrationWindowRule windowRule;

    @BeforeEach
    void setUp() {
        capacityRule = new SectionCapacityRule();
        conflictRule = new TimetableConflictRule();
        windowRule = new RegistrationWindowRule(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 10),
                LocalDate.of(2026, 9, 5),
                LocalDate.of(2026, 9, 20)
        );
    }

    // ========================================================
    // R3 — Section Capacity (T-71 to T-82)
    // ========================================================

    // T-71: Allow registration when section is empty (0 of 30 enrolled)
    @Test
    void testT71_R3_EmptySection() {
        assertTrue(capacityRule.hasAvailableSeat(30, 0));
    }

    // T-72: Allow registration when 5 seats are enrolled out of 30
    @Test
    void testT72_R3_FiveEnrolled() {
        assertTrue(capacityRule.hasAvailableSeat(30, 5));
    }

    // T-73: Allow registration when 10 seats are enrolled out of 30
    @Test
    void testT73_R3_TenEnrolled() {
        assertTrue(capacityRule.hasAvailableSeat(30, 10));
    }

    // T-74: Allow registration when 15 seats are enrolled out of 30
    @Test
    void testT74_R3_FifteenEnrolled() {
        assertTrue(capacityRule.hasAvailableSeat(30, 15));
    }

    // T-75: Allow registration when 29 seats are enrolled out of 30 (one seat left)
    @Test
    void testT75_R3_TwentyNineEnrolled() {
        assertTrue(capacityRule.hasAvailableSeat(30, 29));
    }

    // T-76: Allow registration on smaller section capacity (18 of 20 enrolled)
    @Test
    void testT76_R3_Section20_EighteenEnrolled() {
        assertTrue(capacityRule.hasAvailableSeat(20, 18));
    }

    // T-77: Allow registration on larger section capacity (45 of 50 enrolled)
    @Test
    void testT77_R3_Section50_FortyFiveEnrolled() {
        assertTrue(capacityRule.hasAvailableSeat(50, 45));
    }

    // T-78: Block registration when section reaches full capacity (30 of 30 enrolled)
    @Test
    void testT78_R3_FullSection30() {
        assertFalse(capacityRule.hasAvailableSeat(30, 30));
    }

    // T-79: Block registration when small section is full (20 of 20 enrolled)
    @Test
    void testT79_R3_FullSection20() {
        assertFalse(capacityRule.hasAvailableSeat(20, 20));
    }

    // T-80: Block registration when large section is full (50 of 50 enrolled)
    @Test
    void testT80_R3_FullSection50() {
        assertFalse(capacityRule.hasAvailableSeat(50, 50));
    }

    // T-81: Block registration when enrolled count exceeds capacity (31 of 30)
    @Test
    void testT81_R3_OverCapacity() {
        assertFalse(capacityRule.hasAvailableSeat(30, 31));
    }

    // T-82: Block registration when section capacity is zero
    @Test
    void testT82_R3_ZeroCapacity() {
        assertFalse(capacityRule.hasAvailableSeat(0, 0));
    }

    // ========================================================
    // R4 — Timetable Conflicts (T-83 to T-94)
    // ========================================================

    // T-83: Detect conflict when two sections have identical time on the same day
    @Test
    void testT83_R4_IdenticalTimeSameDay() {
        assertTrue(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20)
        ));
    }

    // T-84: Detect conflict when candidate section starts before existing ends on same day
    @Test
    void testT84_R4_PartialOverlapStart() {
        assertTrue(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(9, 30), LocalTime.of(10, 45)
        ));
    }

    // T-85: Detect conflict when candidate section overlaps middle/end on same day
    @Test
    void testT85_R4_PartialOverlapEnd() {
        assertTrue(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(10, 30), LocalTime.of(11, 50)
        ));
    }

    // T-86: Detect conflict when candidate section encloses existing section on same day
    @Test
    void testT86_R4_EnclosingSlotSameDay() {
        assertTrue(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(9, 0), LocalTime.of(12, 0)
        ));
    }

    // T-87: Detect conflict when candidate section lies inside existing section on same day
    @Test
    void testT87_R4_InsideSlotSameDay() {
        assertTrue(conflictRule.hasConflict(
                "MON", LocalTime.of(9, 0), LocalTime.of(12, 0),
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 0)
        ));
    }

    // T-88: Detect conflict on Sunday afternoon overlapping time slot
    @Test
    void testT88_R4_SundayOverlap() {
        assertTrue(conflictRule.hasConflict(
                "SUN", LocalTime.of(13, 0), LocalTime.of(14, 20),
                "SUN", LocalTime.of(13, 30), LocalTime.of(14, 50)
        ));
    }

    // T-89: No conflict when sections are back-to-back on the same day
    @Test
    void testT89_R4_AdjacentSlotSameDay() {
        assertFalse(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(11, 20), LocalTime.of(12, 40)
        ));
    }

    // T-90: No conflict when there is a gap between two slots on the same day
    @Test
    void testT90_R4_SeparatedSlotSameDay() {
        assertFalse(conflictRule.hasConflict(
                "MON", LocalTime.of(8, 0), LocalTime.of(9, 20),
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20)
        ));
    }

    // T-91: No conflict when same time occurs on Monday vs Tuesday
    @Test
    void testT91_R4_MonVsTueSameTime() {
        assertFalse(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "TUE", LocalTime.of(10, 0), LocalTime.of(11, 20)
        ));
    }

    // T-92: No conflict when same time occurs on Sunday vs Tuesday
    @Test
    void testT92_R4_SunVsTueSameTime() {
        assertFalse(conflictRule.hasConflict(
                "SUN", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "TUE", LocalTime.of(10, 0), LocalTime.of(11, 20)
        ));
    }

    // T-93: No conflict when same time occurs on Wednesday vs Thursday
    @Test
    void testT93_R4_WedVsThuSameTime() {
        assertFalse(conflictRule.hasConflict(
                "WED", LocalTime.of(11, 0), LocalTime.of(12, 20),
                "THU", LocalTime.of(11, 0), LocalTime.of(12, 20)
        ));
    }

    // T-94: No conflict for non-overlapping morning and afternoon slots on different days
    @Test
    void testT94_R4_DifferentDayAndTime() {
        assertFalse(conflictRule.hasConflict(
                "SUN", LocalTime.of(8, 0), LocalTime.of(9, 20),
                "WED", LocalTime.of(14, 0), LocalTime.of(15, 20)
        ));
    }

    // ========================================================
    // R5 — Registration / Drop Windows (T-95 to T-105)
    // ========================================================

    // T-95: Allow adding a course on the first day of add window
    @Test
    void testT95_R5_AddOnStartDate() {
        assertTrue(windowRule.canAdd(LocalDate.of(2026, 9, 1)));
    }

    // T-96: Allow adding a course in the middle of add window
    @Test
    void testT96_R5_AddMidWindow() {
        assertTrue(windowRule.canAdd(LocalDate.of(2026, 9, 5)));
    }

    // T-97: Allow adding a course on the last day of add window
    @Test
    void testT97_R5_AddOnDeadline() {
        assertTrue(windowRule.canAdd(LocalDate.of(2026, 9, 10)));
    }

    // T-98: Block adding a course one day after add deadline
    @Test
    void testT98_R5_AddAfterDeadline() {
        assertFalse(windowRule.canAdd(LocalDate.of(2026, 9, 11)));
    }

    // T-99: Block adding a course before add window opens
    @Test
    void testT99_R5_AddBeforeStartDate() {
        assertFalse(windowRule.canAdd(LocalDate.of(2026, 8, 31)));
    }

    // T-100: Allow dropping a course on the first day of drop window
    @Test
    void testT100_R5_DropOnStartDate() {
        assertTrue(windowRule.canDrop(LocalDate.of(2026, 9, 5)));
    }

    // T-101: Allow dropping a course during active drop window
    @Test
    void testT101_R5_DropMidWindow() {
        assertTrue(windowRule.canDrop(LocalDate.of(2026, 9, 12)));
    }

    // T-102: Allow dropping a course on the last day of drop window
    @Test
    void testT102_R5_DropOnDeadline() {
        assertTrue(windowRule.canDrop(LocalDate.of(2026, 9, 20)));
    }

    // T-103: Block dropping a course one day after drop deadline
    @Test
    void testT103_R5_DropAfterDeadline() {
        assertFalse(windowRule.canDrop(LocalDate.of(2026, 9, 21)));
    }

    // T-104: Block dropping a course before drop window opens
    @Test
    void testT104_R5_DropBeforeStartDate() {
        assertFalse(windowRule.canDrop(LocalDate.of(2026, 9, 4)));
    }

    // T-105: Block dropping a course well past the end of the drop window
    @Test
    void testT105_R5_DropLateAfterPeriod() {
        assertFalse(windowRule.canDrop(LocalDate.of(2026, 10, 1)));
    }
}
