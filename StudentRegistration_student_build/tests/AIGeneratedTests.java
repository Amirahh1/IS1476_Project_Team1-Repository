
import org.junit.jupiter.api.Test;
import registration.*;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class AIGeneratedTests {

    private Student student(Map<String, String> grades) {
        return new Student(
                "S1",
                "AI Test Student",
                3.0,
                60,
                new LinkedHashMap<>(grades)
        );
    }

    private Course course(String code, String... prerequisites) {
        return new Course(
                code,
                code + " Course",
                3,
                Arrays.asList(prerequisites)
        );
    }

    private Registry registry(Map<String, String> grades) {
        Registry r = new Registry();

        r.term = new Term(
                "AI Test Term",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                LocalDate.of(2026, 12, 31)
        );

        r.today = LocalDate.of(2026, 6, 1);

        r.courses.put("C1", course("C1", "P1", "P2"));
        r.courses.put("C2", course("C2"));
        r.courses.put("P1", course("P1"));
        r.courses.put("P2", course("P2"));

        r.sections.put("C1-01",
                new Section("C1-01", "C1", 20, List.of(), 0));

        r.sections.put("C1-02",
                new Section("C1-02", "C1", 20, List.of(), 0));

        r.sections.put("C2-01",
                new Section("C2-01", "C2", 20, List.of(), 0));

        r.sections.put("C2-02",
                new Section("C2-02", "C2", 20, List.of(), 0));

        r.students.put("S1", student(grades));

        return r;
    }

    // R2 - Prerequisites

    @Test
    void AI01_secondMissingPrerequisiteIsRejected() {
        Registry r = registry(Map.of("P1", "B"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertFalse(result.success);
        assertEquals("R2-PREREQUISITE", result.ruleCode);
        assertEquals(0, r.sections.get("C1-01").enrolled());
    }

    @Test
    void AI02_failedPrerequisiteIsRejected() {
        Registry r = registry(Map.of("P1", "F", "P2", "A"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertFalse(result.success);
        assertEquals("R2-PREREQUISITE", result.ruleCode);
    }

    @Test
    void AI03_allPrerequisitesCompletedAllowsRegistration() {
        Registry r = registry(Map.of("P1", "B", "P2", "D"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertTrue(result.success);
    }

    @Test
    void AI04_lowercasePassingGradesAllowRegistration() {
        Registry r = registry(Map.of("P1", "b", "P2", "d"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertTrue(result.success);
    }

    @Test
    void AI05_courseWithoutPrerequisitesAllowsRegistration() {
        Registry r = registry(Map.of());

        RegistrationResult result = r.register("S1", "C2-01");

        assertTrue(result.success);
    }

    // R6 - Course Repetition

    @Test
    void AI06_gradeCPlusBlocksCourseRepetition() {
        Registry r = registry(Map.of("C1", "C+"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
        assertEquals(0, r.sections.get("C1-01").enrolled());
    }

    @Test
    void AI07_gradeBPlusBlocksCourseRepetition() {
        Registry r = registry(Map.of("C1", "B+"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
    }

    @Test
    void AI08_gradeDPlusAllowsCourseRepetition() {
        Registry r = registry(
                Map.of("C1", "D+", "P1", "B", "P2", "B")
        );

        RegistrationResult result = r.register("S1", "C1-01");

        assertTrue(result.success);
    }

    @Test
    void AI09_gradeFAllowsCourseRepetition() {
        Registry r = registry(
                Map.of("C1", "F", "P1", "B", "P2", "B")
        );

        RegistrationResult result = r.register("S1", "C1-01");

        assertTrue(result.success);
    }

    @Test
    void AI10_lowercaseGradeCBlocksCourseRepetition() {
        Registry r = registry(Map.of("C1", "c"));

        RegistrationResult result = r.register("S1", "C1-01");

        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
    }

    // R7 - Duplicate Registration

    @Test
    void AI11_duplicateSectionDoesNotIncreaseEnrollment() {
        Registry r = registry(Map.of());

        assertTrue(r.register("S1", "C2-01").success);
        assertEquals(1, r.sections.get("C2-01").enrolled());

        RegistrationResult result = r.register("S1", "C2-01");

        assertFalse(result.success);
        assertEquals("R0-DUPLICATE", result.ruleCode);
        assertEquals(1, r.sections.get("C2-01").enrolled());
    }

    @Test
    void AI12_anotherSectionOfSameCourseIsRejected() {
        Registry r = registry(Map.of());

        assertTrue(r.register("S1", "C2-01").success);

        RegistrationResult result = r.register("S1", "C2-02");

        assertFalse(result.success);
        assertEquals("R0-DUPLICATE-COURSE", result.ruleCode);
        assertEquals(1, r.sectionIdsFor("S1").size());
    }

    @Test
    void AI13_differentCourseCanBeRegistered() {
        Registry r = registry(
                Map.of("P1", "B", "P2", "B")
        );

        assertTrue(r.register("S1", "C2-01").success);
        assertTrue(r.register("S1", "C1-01").success);

        assertEquals(2, r.sectionIdsFor("S1").size());
    }

    @Test
    void AI14_unknownStudentIsRejected() {
        Registry r = registry(Map.of());

        RegistrationResult result = r.register("UNKNOWN", "C2-01");

        assertFalse(result.success);
        assertEquals("R0-UNKNOWN-STUDENT", result.ruleCode);
    }

    @Test
    void AI15_unknownSectionIsRejected() {
        Registry r = registry(Map.of());

        RegistrationResult result = r.register("S1", "UNKNOWN");

        assertFalse(result.success);
        assertEquals("R0-UNKNOWN-SECTION", result.ruleCode);
    }

    // Additional AI Tests - R2 Prerequisites

    @Test
    void AI16_prerequisiteGradeDPlusAllowsRegistration() {
        Registry r = registry(Map.of("P1", "D+", "P2", "B"));
        assertTrue(r.register("S1", "C1-01").success);
    }

    @Test
    void AI17_prerequisiteGradeCPlusAllowsRegistration() {
        Registry r = registry(Map.of("P1", "C+", "P2", "A"));
        assertTrue(r.register("S1", "C1-01").success);
    }

    @Test
    void AI18_prerequisiteGradeWithSpacesAllowsRegistration() {
        Registry r = registry(Map.of("P1", " D ", "P2", " B "));
        assertTrue(r.register("S1", "C1-01").success);
    }

    @Test
    void AI19_bothPrerequisitesMissingRejectsRegistration() {
        Registry r = registry(Map.of());
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R2-PREREQUISITE", result.ruleCode);
    }

    @Test
    void AI20_firstPrerequisiteMissingRejectsRegistration() {
        Registry r = registry(Map.of("P2", "B"));
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R2-PREREQUISITE", result.ruleCode);
    }

    @Test
    void AI21_secondPrerequisiteFailedRejectsRegistration() {
        Registry r = registry(Map.of("P1", "A", "P2", "F"));
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R2-PREREQUISITE", result.ruleCode);
    }

    // Additional AI Tests - R6 Course Repetition

    @Test
    void AI22_gradeAPlusBlocksCourseRepetition() {
        Registry r = registry(Map.of("C1", "A+"));
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
    }

    @Test
    void AI23_gradeBBlocksCourseRepetition() {
        Registry r = registry(Map.of("C1", "B"));
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
    }

    @Test
    void AI24_gradeCBlocksCourseRepetition() {
        Registry r = registry(Map.of("C1", "C"));
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
    }

    @Test
    void AI25_gradeDAllowsCourseRepetition() {
        Registry r = registry(
                Map.of("C1", "D", "P1", "B", "P2", "B")
        );
        assertTrue(r.register("S1", "C1-01").success);
    }

    @Test
    void AI26_courseNeverTakenAllowsRegistration() {
        Registry r = registry(Map.of("P1", "B", "P2", "B"));
        assertTrue(r.register("S1", "C1-01").success);
    }

    @Test
    void AI27_repeatBlockedBeforePrerequisiteCheck() {
        Registry r = registry(Map.of("C1", "C+", "P1", "F"));
        RegistrationResult result = r.register("S1", "C1-01");
        assertFalse(result.success);
        assertEquals("R6-REPEAT", result.ruleCode);
    }

    // Additional AI Tests - R7 Duplicate Registration

    @Test
    void AI28_duplicateRegistrationKeepsOneEnrollment() {
        Registry r = registry(Map.of());
        r.register("S1", "C2-01");
        r.register("S1", "C2-01");
        assertEquals(1, r.sectionIdsFor("S1").size());
    }

    @Test
    void AI29_duplicateCourseSectionIsRejected() {
        Registry r = registry(Map.of());
        assertTrue(r.register("S1", "C2-01").success);

        RegistrationResult result = r.register("S1", "C2-02");

        assertFalse(result.success);
        assertEquals("R0-DUPLICATE-COURSE", result.ruleCode);
    }

    @Test
    void AI30_duplicateCourseDoesNotIncreaseSecondSectionEnrollment() {
        Registry r = registry(Map.of());
        assertTrue(r.register("S1", "C2-01").success);

        r.register("S1", "C2-02");

        assertEquals(0, r.sections.get("C2-02").enrolled());
    }

    @Test
    void AI31_differentCourseRegistrationKeepsBothSections() {
        Registry r = registry(Map.of("P1", "B", "P2", "B"));

        assertTrue(r.register("S1", "C2-01").success);
        assertTrue(r.register("S1", "C1-01").success);

        assertTrue(r.sectionIdsFor("S1").contains("C2-01"));
        assertTrue(r.sectionIdsFor("S1").contains("C1-01"));
    }

    @Test
    void AI32_unknownStudentDoesNotReserveSeat() {
        Registry r = registry(Map.of());

        RegistrationResult result = r.register("UNKNOWN", "C2-01");

        assertFalse(result.success);
        assertEquals(0, r.sections.get("C2-01").enrolled());
    }

    @Test
    void AI33_unknownSectionDoesNotCreateEnrollment() {
        Registry r = registry(Map.of());

        RegistrationResult result = r.register("S1", "UNKNOWN");

        assertFalse(result.success);
        assertTrue(r.sectionIdsFor("S1").isEmpty());
    }

    @Test
    void AI34_successfulRegistrationReservesOneSeat() {
        Registry r = registry(Map.of());

        assertTrue(r.register("S1", "C2-01").success);

        assertEquals(1, r.sections.get("C2-01").enrolled());
        assertEquals(19, r.sections.get("C2-01").seatsAvailable());
    }

    @Test
    void AI35_rejectedDuplicateDoesNotReserveExtraSeat() {
        Registry r = registry(Map.of());

        assertTrue(r.register("S1", "C2-01").success);
        RegistrationResult result = r.register("S1", "C2-01");

        assertFalse(result.success);
        assertEquals(1, r.sections.get("C2-01").enrolled());
        assertEquals(19, r.sections.get("C2-01").seatsAvailable());
    }

}
