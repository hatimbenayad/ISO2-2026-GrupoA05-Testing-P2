package es.uclm.esi.iso2.scholarship;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Boundary value analysis (BV01–BV36) and error guessing (EG01–EG17) suite for {@link StudentProfile},
 * taken from §4.2 and §4.3 of ISO2-2026-GrupoA05-Testing-P2.pdf (TW.02.01, Problem 2 — University
 * Scholarships). Every case builds a profile with the five values of the PDF table and checks either the
 * category returned by {@link ScholarshipEvaluator} or the field named by {@link InvalidStudentProfileException}.
 * Together the 53 cases kill the 53 killable mutants of §10.1.
 */
class StudentProfileTest {

    private ScholarshipEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new ScholarshipEvaluator();
    }

    private ScholarshipCategory evaluate(double gpa, BigDecimal familyIncome, double campusDistanceKm,
                                         double disabilityPercentage, int numberOfSiblings) {
        return evaluator.evaluate(
                new StudentProfile(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings));
    }

    private static void assertRejected(double gpa, BigDecimal familyIncome, double campusDistanceKm,
                                       double disabilityPercentage, int numberOfSiblings, String field) {
        InvalidStudentProfileException ex = assertThrows(
                InvalidStudentProfileException.class,
                () -> new StudentProfile(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings));
        assertTrue(ex.getMessage().startsWith(field), ex.getMessage());
    }

    // ------------------------------------------------------------------ §4.2 Boundary value analysis

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource({
        "BV02, 0.0, 25000, 20.0, 10.0, 1, NONE",
        "BV03, 10.0, 25000, 20.0, 10.0, 1, EXCELLENCE",
        "BV05, 8.49, 25000, 20.0, 10.0, 1, NONE",
        "BV06, 8.5, 25000, 20.0, 10.0, 1, EXCELLENCE",
        "BV07, 6.49, 18000, 80.0, 10.0, 1, NONE",
        "BV08, 6.5, 18000, 80.0, 10.0, 1, RESIDENCE",
        "BV09, 8.49, 18000, 80.0, 10.0, 1, RESIDENCE",
        "BV10, 8.5, 18000, 80.0, 10.0, 1, EXCELLENCE",
        "BV11, 4.99, 40000, 20.0, 50.0, 1, NONE",
        "BV12, 5.0, 40000, 20.0, 50.0, 1, INCLUSION",
        "BV13, 4.99, 10000, 20.0, 10.0, 3, NONE",
        "BV14, 5.0, 10000, 20.0, 10.0, 3, LARGE_FAMILY",
        "BV16, 9.0, 0, 20.0, 10.0, 1, EXCELLENCE",
        "BV17, 9.0, 29999.99, 20.0, 10.0, 1, EXCELLENCE",
        "BV18, 9.0, 30000, 20.0, 10.0, 1, NONE",
        "BV19, 7.5, 19999.99, 80.0, 10.0, 1, RESIDENCE",
        "BV20, 7.5, 20000, 80.0, 10.0, 1, NONE",
        "BV21, 5.5, 14999.99, 20.0, 10.0, 3, LARGE_FAMILY",
        "BV22, 5.5, 15000, 20.0, 10.0, 3, NONE",
        "BV24, 7.5, 18000, 0.0, 10.0, 1, NONE",
        "BV25, 7.5, 18000, 50.0, 10.0, 1, NONE",
        "BV26, 7.5, 18000, 50.01, 10.0, 1, RESIDENCE",
        "BV28, 5.5, 40000, 20.0, 0.0, 1, NONE",
        "BV29, 5.5, 40000, 20.0, 32.99, 1, NONE",
        "BV30, 5.5, 40000, 20.0, 33.0, 1, INCLUSION",
        "BV31, 5.5, 40000, 20.0, 100.0, 1, INCLUSION",
        "BV34, 5.5, 10000, 20.0, 10.0, 0, NONE",
        "BV35, 5.5, 10000, 20.0, 10.0, 2, NONE",
        "BV36, 5.5, 10000, 20.0, 10.0, 3, LARGE_FAMILY"
    })
    @DisplayName("BV01–BV36: valid boundary values give the expected category")
    void boundaryValuesValid(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                             double disabilityPercentage, int numberOfSiblings, ScholarshipCategory expected) {
        assertEquals(expected, evaluate(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings),
                id);
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> exception ({6})")
    @CsvSource({
        "BV01, -0.01, 25000, 20.0, 10.0, 1, gpa",
        "BV04, 10.01, 25000, 20.0, 10.0, 1, gpa",
        "BV15, 9.0, -0.01, 20.0, 10.0, 1, familyIncome",
        "BV23, 7.5, 18000, -0.01, 10.0, 1, campusDistanceKm",
        "BV27, 5.5, 40000, 20.0, -0.01, 1, disabilityPercentage",
        "BV32, 5.5, 40000, 20.0, 100.01, 1, disabilityPercentage",
        "BV33, 5.5, 10000, 20.0, 10.0, -1, numberOfSiblings"
    })
    @DisplayName("BV01–BV36: values just outside a validity limit are rejected naming the field")
    void boundaryValuesInvalid(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                               double disabilityPercentage, int numberOfSiblings, String field) {
        assertRejected(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings, field);
    }

    // ------------------------------------------------------------------ §4.3 Error guessing

    @Test
    @DisplayName("EG01: evaluate(null) throws InvalidStudentProfileException naming student")
    void evaluateNullStudent() {
        InvalidStudentProfileException ex =
                assertThrows(InvalidStudentProfileException.class, () -> evaluator.evaluate(null));
        assertTrue(ex.getMessage().startsWith("student"), ex.getMessage());
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> exception ({6})")
    @CsvSource(
            nullValues = "NULL",
            value = {
                "EG02, 5.5, NULL, 20.0, 10.0, 1, familyIncome",
                "EG03, Infinity, 25000, 20.0, 10.0, 1, gpa",
                "EG04, -Infinity, 25000, 20.0, 10.0, 1, gpa",
                "EG05, 7.5, 18000, Infinity, 10.0, 1, campusDistanceKm",
                "EG06, 5.5, 40000, 20.0, NaN, 1, disabilityPercentage",
                "EG17, NaN, 25000, 20.0, 10.0, 1, gpa"
            })
    @DisplayName("EG02–EG06, EG17: null and non-finite values are rejected naming the field")
    void errorGuessingInvalid(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                              double disabilityPercentage, int numberOfSiblings, String field) {
        assertRejected(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings, field);
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource({
        "EG07, -0.0, 25000, 20.0, 10.0, 1, NONE",
        "EG08, 5.5, 15000.00, 20.0, 10.0, 3, NONE",
        "EG09, 5.5, 1E+12, 20.0, 10.0, 3, NONE",
        "EG10, 5.5, 10000, 20.0, 10.0, 2147483647, LARGE_FAMILY",
        "EG11, 9.0, 10000, 80.0, 50.0, 4, EXCELLENCE",
        "EG12, 7.5, 10000, 80.0, 50.0, 4, INCLUSION",
        "EG13, 7.5, 10000, 80.0, 10.0, 4, RESIDENCE",
        "EG14, 9.0, 30000, 80.0, 10.0, 4, NONE",
        "EG15, 9.0, 40000, 20.0, 33.0, 1, INCLUSION",
        "EG16, 6.4999999999, 18000, 80.0, 10.0, 1, NONE"
    })
    @DisplayName("EG07–EG16: negative zero, BigDecimal scale, huge values, rule priority and floating point")
    void errorGuessingValid(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                            double disabilityPercentage, int numberOfSiblings, ScholarshipCategory expected) {
        assertEquals(expected, evaluate(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings),
                id);
    }

    // ------------------------------------------------------------------ §6 Each-choice

    /**
     * Runs one each-choice row: an expected value in upper case is a {@link ScholarshipCategory},
     * otherwise it is the field that {@link InvalidStudentProfileException} must name first.
     */
    private void assertEachChoice(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                                  double disabilityPercentage, int numberOfSiblings, String expected) {
        if (Character.isUpperCase(expected.charAt(0))) {
            assertEquals(ScholarshipCategory.valueOf(expected),
                    evaluate(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings), id);
        } else {
            assertRejected(gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings, expected);
        }
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource(nullValues = "NULL", value = {
        "EC01, -1.0, NULL, -5.0, -1.0, -1, gpa",
        "EC02, 3.0, -1000, 20.0, 10.0, 1, familyIncome",
        "EC03, 5.5, 10000, 80.0, 50.0, 4, INCLUSION",
        "EC04, 7.5, 17000, NaN, 101.0, -1, campusDistanceKm",
        "EC05, 9.0, 25000, 20.0, NaN, 1, disabilityPercentage",
        "EC06, 11.0, 40000, 80.0, 10.0, 4, gpa",
        "EC07, NaN, 10000, 20.0, 50.0, 1, gpa"
    })
    @DisplayName("EC01–EC07: minimal each-choice suite, only the first invalid field is observed (§6.1)")
    void eachChoiceMinimal(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                           double disabilityPercentage, int numberOfSiblings, String expected) {
        assertEachChoice(id, gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings, expected);
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource(nullValues = "NULL", value = {
        "ER01, 3.0, 10000, 20.0, 10.0, 1, NONE",
        "ER02, 5.5, 17000, 80.0, 50.0, 4, INCLUSION",
        "ER03, 7.5, 25000, 20.0, 10.0, 4, NONE",
        "ER04, 9.0, 40000, 80.0, 50.0, 1, INCLUSION",
        "ER05, -1.0, 10000, 20.0, 10.0, 1, gpa",
        "ER06, 11.0, 10000, 20.0, 10.0, 1, gpa",
        "ER07, NaN, 10000, 20.0, 10.0, 1, gpa",
        "ER08, 3.0, NULL, 20.0, 10.0, 1, familyIncome",
        "ER09, 3.0, -1000, 20.0, 10.0, 1, familyIncome",
        "ER10, 3.0, 10000, -5.0, 10.0, 1, campusDistanceKm",
        "ER11, 3.0, 10000, NaN, 10.0, 1, campusDistanceKm",
        "ER12, 3.0, 10000, 20.0, -1.0, 1, disabilityPercentage",
        "ER13, 3.0, 10000, 20.0, 101.0, 1, disabilityPercentage",
        "ER14, 3.0, 10000, 20.0, NaN, 1, disabilityPercentage",
        "ER15, 3.0, 10000, 20.0, 10.0, -1, numberOfSiblings"
    })
    @DisplayName("ER01–ER15: each-choice with every invalid value isolated among valid ones (§6.2)")
    void eachChoiceIsolatedInvalids(String id, double gpa, BigDecimal familyIncome, double campusDistanceKm,
                                    double disabilityPercentage, int numberOfSiblings, String expected) {
        assertEachChoice(id, gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings, expected);
    }

    // ------------------------------------------------------------------ edge behaviours of §10.3

    @Test
    @DisplayName("EG07: -0.0 is accepted as a valid GPA and kept as negative zero")
    void negativeZeroGpaIsAccepted() {
        StudentProfile profile = new StudentProfile(-0.0, new BigDecimal("25000"), 20.0, 10.0, 1);

        assertAll(
                () -> assertEquals(0, Double.compare(-0.0, profile.getGpa())),
                () -> assertEquals(ScholarshipCategory.NONE, evaluator.evaluate(profile)));
    }

    @Test
    @DisplayName("EG08: 15000.00 keeps its scale but compareTo treats it as the 15000 limit")
    void bigDecimalScaleUsesCompareTo() {
        StudentProfile profile = new StudentProfile(5.5, new BigDecimal("15000.00"), 20.0, 10.0, 3);

        assertAll(
                () -> assertEquals(new BigDecimal("15000.00"), profile.getFamilyIncome()),
                () -> assertFalse(profile.getFamilyIncome().equals(new BigDecimal("15000"))),
                () -> assertEquals(0, profile.getFamilyIncome().compareTo(new BigDecimal("15000"))),
                () -> assertEquals(ScholarshipCategory.NONE, evaluator.evaluate(profile)));
    }

    @Test
    @DisplayName("Getters return the five values given to the constructor")
    void gettersReturnConstructorValues() {
        StudentProfile profile = new StudentProfile(7.5, new BigDecimal("18000.50"), 80.0, 12.5, 2);

        assertAll(
                () -> assertEquals(7.5, profile.getGpa()),
                () -> assertEquals(new BigDecimal("18000.50"), profile.getFamilyIncome()),
                () -> assertEquals(80.0, profile.getCampusDistanceKm()),
                () -> assertEquals(12.5, profile.getDisabilityPercentage()),
                () -> assertEquals(2, profile.getNumberOfSiblings()));
    }

    @Test
    @DisplayName("toString lists the five profile values")
    void toStringListsAllValues() {
        StudentProfile profile = new StudentProfile(7.5, new BigDecimal("18000.50"), 80.0, 12.5, 2);

        assertEquals("StudentProfile{gpa=7.5, familyIncome=18000.50, campusDistanceKm=80.0, "
                + "disabilityPercentage=12.5, numberOfSiblings=2}", profile.toString());
    }

    @Test
    @DisplayName("InvalidStudentProfileException is an IllegalArgumentException")
    void exceptionIsIllegalArgument() {
        assertTrue(IllegalArgumentException.class.isAssignableFrom(InvalidStudentProfileException.class));
    }
}
