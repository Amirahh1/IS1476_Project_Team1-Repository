    
import org.junit.jupiter.api.Test;
import registration.*;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.*;

public class AICreditRulesTests {

    private Student student(double gpa, int completedCredits) {
        return new Student(
                "AI1",
                "AI Test Student",
                gpa,
                completedCredits,
                new LinkedHashMap<>(Map.of())
        );
    }

    private void checkRegistration(double gpa, int completed,
                                   int total, boolean accepted) {
        Student s = student(gpa, completed);
        int limit = RegistrationRules.maxCreditsFor(s);

        assertEquals(accepted,
                !RegistrationRules.exceedsCreditLimit(total - 3, 3, limit));
    }

    // TC-01: Below the standard limit
    @Test
    void TC01() {
        checkRegistration(3.00, 90, 15, true);
    }

    // TC-02: One credit below the standard limit
    @Test
    void TC02() {
        checkRegistration(3.00, 90, 17, true);
    }

    // TC-03: Exact standard limit
    @Test
    void TC03() {
        checkRegistration(3.00, 90, 18, true);
    }

    // TC-04: Above the standard limit
    @Test
    void TC04() {
        checkRegistration(3.00, 90, 19, false);
    }

    // TC-05: Significantly above the standard limit
    @Test
    void TC05() {
        checkRegistration(3.00, 90, 24, false);
    }

    // TC-06: GPA immediately above 2.00
    @Test
    void TC06() {
        checkRegistration(2.01, 90, 18, true);
    }

    // TC-07: GPA exactly 2.00
    @Test
    void TC07() {
        checkRegistration(2.00, 90, 18, true);
    }

    // TC-08: GPA immediately below 2.00
    @Test
    void TC08() {
        checkRegistration(1.99, 90, 18, false);
    }

    // TC-09: Below the warning limit
    @Test
    void TC09() {
        checkRegistration(1.50, 90, 9, true);
    }

    // TC-10: One credit below the warning limit
    @Test
    void TC10() {
        checkRegistration(1.50, 90, 11, true);
    }

    // TC-11: Exact warning limit
    @Test
    void TC11() {
        checkRegistration(1.50, 90, 12, true);
    }

    // TC-12: Above the warning limit
    @Test
    void TC12() {
        checkRegistration(1.50, 90, 13, false);
    }

    // TC-13: Significantly above the warning limit
    @Test
    void TC13() {
        checkRegistration(1.50, 90, 18, false);
    }

    // TC-14: GPA 1.99 with 12 credits
    @Test
    void TC14() {
        checkRegistration(1.99, 90, 12, true);
    }

    // TC-15: GPA 1.99 with 13 credits
    @Test
    void TC15() {
        checkRegistration(1.99, 90, 13, false);
    }

    // TC-16: GPA 2.00 with 13 credits
    @Test
    void TC16() {
        checkRegistration(2.00, 90, 13, true);
    }

    // TC-17: GPA 2.00 with 19 credits
    @Test
    void TC17() {
        checkRegistration(2.00, 90, 19, false);
    }

    // TC-18: Graduating student with 18 credits
    @Test
    void TC18() {
        checkRegistration(3.00, 113, 18, true);
    }

    // TC-19: Graduating student with 20 credits
    @Test
    void TC19() {
        checkRegistration(3.00, 113, 20, true);
    }

    // TC-20: Exact graduating limit
    @Test
    void TC20() {
        checkRegistration(3.00, 113, 21, true);
    }

    // TC-21: Above the graduating limit
    @Test
    void TC21() {
        checkRegistration(3.00, 113, 22, false);
    }

    // TC-22: Graduating student with 24 credits
    @Test
    void TC22() {
        checkRegistration(3.00, 113, 24, false);
    }

    // TC-23: Student with 20 remaining credits
    @Test
    void TC23() {
        checkRegistration(3.00, 114, 20, true);
    }

    // TC-24: Student with 21 remaining credits
    @Test
    void TC24() {
        checkRegistration(3.00, 113, 21, true);
    }

    // TC-25: Student with 22 remaining credits
    @Test
    void TC25() {
        checkRegistration(3.00, 112, 21, false);
    }

    // TC-26: Non-graduating student with 18 credits
    @Test
    void TC26() {
        checkRegistration(3.00, 112, 18, true);
    }

    // TC-27: Remaining credits for a new student
    @Test
    void TC27() {
        Student s = student(3.00, 0);
        assertEquals(134, s.creditsRemaining());
    }

    // TC-28: Remaining credits at graduating threshold
    @Test
    void TC28() {
        Student s = student(3.00, 113);
        assertEquals(21, s.creditsRemaining());
    }

    // TC-29: One credit remaining
    @Test
    void TC29() {
        Student s = student(3.00, 133);
        assertEquals(1, s.creditsRemaining());
    }

    // TC-30: Degree credits completed
    @Test
    void TC30() {
        Student s = student(3.00, 134);
        assertEquals(0, s.creditsRemaining());
    }

    // TC-31: Final-term warning student with 13 credits
    @Test
    void TC31() {
        checkRegistration(1.50, 113, 13, true);
    }

    // TC-32: Final-term regular student with 19 credits
    @Test
    void TC32() {
        checkRegistration(3.00, 113, 19, true);
    }

    // TC-33: Final-term warning student with 21 credits
    @Test
    void TC33() {
        checkRegistration(1.50, 113, 21, true);
    }

    // TC-34: Final-term warning student with 22 credits
    @Test
    void TC34() {
        checkRegistration(1.50, 113, 22, false);
    }

    // TC-35: Warning student outside the final term
    @Test
    void TC35() {
        checkRegistration(1.50, 112, 13, false);
    }
}


