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

    // R3 - T-71: Allow registration when section is empty (0 enrolled out of 30)
    @Test
    void testT71_R3_EmptySectionAllowed() {
        assertTrue(capacityRule.hasAvailableSeat(30, 0));
    }

    // R3 - T-75: Allow registration when section has one remaining seat (29 out of 30)
    @Test
    void testT75_R3_NearFullSectionAllowed() {
        assertTrue(capacityRule.hasAvailableSeat(30, 29));
    }

    // R3 - T-78: Block registration when section reaches full capacity (30 out of 30)
    @Test
    void testT78_R3_FullSectionBlocked() {
        assertFalse(capacityRule.hasAvailableSeat(30, 30));
    }

    // R3 - T-82: Block registration when section capacity is zero
    @Test
    void testT82_R3_ZeroCapacityBlocked() {
        assertFalse(capacityRule.hasAvailableSeat(0, 0));
    }

    // R4 - T-85: Block registration when time slots overlap on the same day
    @Test
    void testT85_R4_OverlappingSameDayBlocked() {
        assertTrue(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(10, 30), LocalTime.of(11, 50)
        ));
    }

    // R4 - T-89: Allow registration when time slots are back-to-back without overlap
    @Test
    void testT89_R4_AdjacentSameDayAllowed() {
        assertFalse(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "MON", LocalTime.of(11, 20), LocalTime.of(12, 40)
        ));
    }

    // R4 - T-93: Allow registration when time matches on different days
    @Test
    void testT93_R4_DifferentDayAllowed() {
        assertFalse(conflictRule.hasConflict(
                "MON", LocalTime.of(10, 0), LocalTime.of(11, 20),
                "TUE", LocalTime.of(10, 0), LocalTime.of(11, 20)
        ));
    }

    // R5 - T-97: Allow course registration on the last day of add window
    @Test
    void testT97_R5_AddOnDeadlineAllowed() {
        assertTrue(windowRule.canAdd(LocalDate.of(2026, 9, 10)));
    }

    // R5 - T-98: Block course registration after add deadline has passed
    @Test
    void testT98_R5_AddAfterDeadlineBlocked() {
        assertFalse(windowRule.canAdd(LocalDate.of(2026, 9, 11)));
    }

    // R5 - T-99: Allow dropping a course within the allowed drop window
    @Test
    void testT99_R5_DropWithinWindowAllowed() {
        assertTrue(windowRule.canDrop(LocalDate.of(2026, 9, 12)));
    }

    // R5 - T-100: Block dropping a course after drop window ends
    @Test
    void testT100_R5_DropAfterDeadlineBlocked() {
        assertFalse(windowRule.canDrop(LocalDate.of(2026, 9, 21)));
    }
}
