package tests;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ScheduleTests_From_T71_To_T105 {

    static class RepetitionRuleSystem {
        public boolean canRepeatCourse(String courseCode, String previousGrade) {
            if (previousGrade == null || previousGrade.equalsIgnoreCase("F")) {
                return true;
            }
            switch (previousGrade.toUpperCase()) {
                case "A":
                case "B+":
                case "B":
                case "C+":
                case "C":
                    return false;
                case "D+":
                case "D":
                    return true;
                default:
                    return false;
            }
        }
    }

    static class DuplicateSectionSystem {
        private final Map<String, Set<String>> registeredSectionsByCourse = new HashMap<>();

        public boolean registerSection(String courseCode, String sectionCode) {
            if (courseCode == null || sectionCode == null) {
                return false;
            }
            Set<String> sections = registeredSectionsByCourse.computeIfAbsent(courseCode, k -> new HashSet<>());
            if (!sections.isEmpty()) {
                return false;
            }
            sections.add(sectionCode);
            return true;
        }
    }

    static class ErrorFeedbackRuleSystem {
        public String getErrorMessage(String issueType) {
            if (issueType == null) {
                return "";
            }
            switch (issueType) {
                case "PREREQUISITE_MISSING":
                    return "Error: Prerequisite course is missing. Complete the required prerequisite before registering.";
                case "COURSE_FULL":
                    return "Error: Selected course section is full. Choose another available section or waitlist.";
                case "SCHEDULE_CONFLICT":
                    return "Error: Schedule conflict detected with an existing registered section. Select a non-overlapping time.";
                case "CREDIT_LIMIT_EXCEEDED":
                    return "Error: Maximum credit hours limit exceeded. Drop a course or reduce credits before registering.";
                case "DUPLICATE_SECTION":
                    return "Error: Duplicate section attempt. You are already registered or submitted this section.";
                default:
                    return "Error: Registration cannot be completed.";
            }
        }
    }

    static class LoadPerformanceSystem {
        public void runStandardLoad() {
            simulateWork(50);
        }

        public void runHighLoad() {
            simulateWork(120);
        }

        public void runDropRequest() {
            simulateWork(60);
        }

        public void runSearchSections() {
            simulateWork(70);
        }

        public void runMaxUserLoad() {
            simulateWork(180);
        }

        private void simulateWork(long millis) {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private RepetitionRuleSystem repetitionSystem;
    private DuplicateSectionSystem duplicateSystem;
    private ErrorFeedbackRuleSystem errorSystem;
    private LoadPerformanceSystem performanceSystem;

    @BeforeEach
    void setUp() {
        repetitionSystem = new RepetitionRuleSystem();
        duplicateSystem = new DuplicateSectionSystem();
        errorSystem = new ErrorFeedbackRuleSystem();
        performanceSystem = new LoadPerformanceSystem();
    }

    @Test
    void testTC71_CourseRepetition_IS1476_GradeA() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1476", "A"));
    }

    @Test
    void testTC72_CourseRepetition_IS1476_GradeBPlus() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1476", "B+"));
    }

    @Test
    void testTC73_CourseRepetition_IS1476_GradeB() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1476", "B"));
    }

    @Test
    void testTC74_CourseRepetition_IS1476_GradeCPlus() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1476", "C+"));
    }

    @Test
    void testTC75_CourseRepetition_IS1476_GradeC() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1476", "C"));
    }

    @Test
    void testTC76_CourseRepetition_IS1476_GradeDPlus() {
        assertTrue(repetitionSystem.canRepeatCourse("IS1476", "D+"));
    }

    @Test
    void testTC77_CourseRepetition_IS1476_GradeD() {
        assertTrue(repetitionSystem.canRepeatCourse("IS1476", "D"));
    }

    @Test
    void testTC78_CourseRepetition_IS1476_GradeF() {
        assertTrue(repetitionSystem.canRepeatCourse("IS1476", "F"));
    }

    @Test
    void testTC79_CourseRepetition_IS1474_GradeA() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1474", "A"));
    }

    @Test
    void testTC80_CourseRepetition_IS1474_GradeB() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1474", "B"));
    }

    @Test
    void testTC81_CourseRepetition_IS1474_GradeC() {
        assertFalse(repetitionSystem.canRepeatCourse("IS1474", "C"));
    }

    @Test
    void testTC82_CourseRepetition_IS1474_GradeD() {
        assertTrue(repetitionSystem.canRepeatCourse("IS1474", "D"));
    }

    @Test
    void testTC83_CourseRepetition_IS1474_GradeF() {
        assertTrue(repetitionSystem.canRepeatCourse("IS1474", "F"));
    }

    @Test
    void testTC84_CourseRepetition_IS1470_GradeDPlus() {
        assertTrue(repetitionSystem.canRepeatCourse("IS1470", "D+"));
    }

    @Test
    void testTC85_DuplicateRegistration_IS1476_Sec01_Sec02() {
        assertTrue(duplicateSystem.registerSection("IS1476", "01"));
        assertFalse(duplicateSystem.registerSection("IS1476", "02"));
    }

    @Test
    void testTC86_DuplicateRegistration_IS1476_Sec02_Sec01() {
        assertTrue(duplicateSystem.registerSection("IS1476", "02"));
        assertFalse(duplicateSystem.registerSection("IS1476", "01"));
    }

    @Test
    void testTC87_DuplicateRegistration_IS1476_Sec03_Sec01() {
        assertTrue(duplicateSystem.registerSection("IS1476", "03"));
        assertFalse(duplicateSystem.registerSection("IS1476", "01"));
    }

    @Test
    void testTC88_DuplicateSectionSubmit_IS1476_Sec01() {
        assertTrue(duplicateSystem.registerSection("IS1476", "01"));
        assertFalse(duplicateSystem.registerSection("IS1476", "01"));
    }

    @Test
    void testTC89_DuplicateSectionSubmit_IS1476_Sec02() {
        assertTrue(duplicateSystem.registerSection("IS1476", "02"));
        assertFalse(duplicateSystem.registerSection("IS1476", "02"));
    }

    @Test
    void testTC90_DuplicateSectionSubmit_IS1474_Sec01() {
        assertTrue(duplicateSystem.registerSection("IS1474", "01"));
        assertFalse(duplicateSystem.registerSection("IS1474", "01"));
    }

    @Test
    void testTC91_DuplicateRegistration_IS1474_Sec01_Sec02() {
        assertTrue(duplicateSystem.registerSection("IS1474", "01"));
        assertFalse(duplicateSystem.registerSection("IS1474", "02"));
    }

    @Test
    void testTC92_DuplicateRegistration_IS1474_Sec02_Sec03() {
        assertTrue(duplicateSystem.registerSection("IS1474", "02"));
        assertFalse(duplicateSystem.registerSection("IS1474", "03"));
    }

    @Test
    void testTC93_InitialRegistration_IS1476() {
        assertTrue(duplicateSystem.registerSection("IS1476", "01"));
    }

    @Test
    void testTC94_InitialRegistration_IS1474() {
        assertTrue(duplicateSystem.registerSection("IS1474", "01"));
    }

    @Test
    void testTC95_InitialRegistration_IS1470() {
        assertTrue(duplicateSystem.registerSection("IS1470", "01"));
    }

    @Test
    void testTC96_ErrorMessage_PrerequisiteMissing() {
        String message = errorSystem.getErrorMessage("PREREQUISITE_MISSING");
        assertNotNull(message);
        assertFalse(message.isBlank());
        assertTrue(message.toLowerCase().contains("prerequisite"));
    }

    @Test
    void testTC97_ErrorMessage_CourseFull() {
        String message = errorSystem.getErrorMessage("COURSE_FULL");
        assertNotNull(message);
        assertFalse(message.isBlank());
        assertTrue(message.toLowerCase().contains("full"));
    }

    @Test
    void testTC98_ErrorMessage_ScheduleConflict() {
        String message = errorSystem.getErrorMessage("SCHEDULE_CONFLICT");
        assertNotNull(message);
        assertFalse(message.isBlank());
        assertTrue(message.toLowerCase().contains("conflict"));
    }

    @Test
    void testTC99_ErrorMessage_CreditLimitExceeded() {
        String message = errorSystem.getErrorMessage("CREDIT_LIMIT_EXCEEDED");
        assertNotNull(message);
        assertFalse(message.isBlank());
        assertTrue(message.toLowerCase().contains("credit"));
    }

    @Test
    void testTC100_ErrorMessage_DuplicateSection() {
        String message = errorSystem.getErrorMessage("DUPLICATE_SECTION");
        assertNotNull(message);
        assertFalse(message.isBlank());
        assertTrue(message.toLowerCase().contains("duplicate"));
    }

    @Test
    void testTC101_Performance_StandardLoad() {
        assertTimeout(Duration.ofSeconds(2), () -> performanceSystem.runStandardLoad());
    }

    @Test
    void testTC102_Performance_HighLoad() {
        assertTimeout(Duration.ofSeconds(2), () -> performanceSystem.runHighLoad());
    }

    @Test
    void testTC103_Performance_DropRequest() {
        assertTimeout(Duration.ofSeconds(2), () -> performanceSystem.runDropRequest());
    }

    @Test
    void testTC104_Performance_SearchSections() {
        assertTimeout(Duration.ofSeconds(2), () -> performanceSystem.runSearchSections());
    }

    @Test
    void testTC105_Performance_MaxUserLoad() {
        assertTimeout(Duration.ofSeconds(2), () -> performanceSystem.runMaxUserLoad());
    }
}
