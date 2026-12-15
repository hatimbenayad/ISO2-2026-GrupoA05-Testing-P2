package es.uclm.esi.iso2.scholarship;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Unit tests for {@link ScholarshipEvaluator} and {@link ScholarshipCategory}
 * derived from TW.02.01 (Problem 2 — University Scholarships).
 */
class ScholarshipEvaluatorTest {

    private ScholarshipEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new ScholarshipEvaluator();
    }

    @Test
    @DisplayName("MC13: evaluate(null) throws InvalidStudentProfileException naming student")
    void evaluateNullProfileThrowsException() {
        InvalidStudentProfileException ex =
                assertThrows(InvalidStudentProfileException.class, () -> evaluator.evaluate(null));
        assertTrue(ex.getMessage().contains("student"));
    }

    @ParameterizedTest(name = "{0}: invalid ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource(
            nullValues = "NULL",
            value = {
                "MC02, NaN, 40000, 20.0, 10.0, 1, gpa",
                "MC03, -0.01, 40000, 20.0, 10.0, 1, gpa",
                "MC04, 10.01, 40000, 20.0, 10.0, 1, gpa",
                "MC05, 5.0, NULL, 20.0, 10.0, 1, familyIncome",
                "MC06, 5.0, -0.01, 20.0, 10.0, 1, familyIncome",
                "MC07, 5.0, 40000, NaN, 10.0, 1, campusDistanceKm",
                "MC08, 5.0, 40000, -0.01, 10.0, 1, campusDistanceKm",
                "MC09, 5.0, 40000, 20.0, NaN, 1, disabilityPercentage",
                "MC10, 5.0, 40000, 20.0, -0.01, 1, disabilityPercentage",
                "MC11, 5.0, 40000, 20.0, 100.01, 1, disabilityPercentage",
                "MC12, 5.0, 40000, 20.0, 10.0, -1, numberOfSiblings"
            })
    @DisplayName("MC02–MC12: MC/DC constructor validation vectors")
    void mcdcConstructorInvalidVectors(
            String id,
            double gpa,
            BigDecimal familyIncome,
            double campusDistanceKm,
            double disabilityPercentage,
            int numberOfSiblings,
            String expectedField) {
        InvalidStudentProfileException ex = assertThrows(
                InvalidStudentProfileException.class,
                () -> new StudentProfile(
                        gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings));
        assertTrue(ex.getMessage().contains(expectedField));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource({
        "MC01, 5.0, 40000, 20.0, 10.0, 1, NONE",
        "MC14, 8.5, 29999.99, 20.0, 10.0, 1, EXCELLENCE",
        "MC15, 8.49, 29999.99, 20.0, 10.0, 1, NONE",
        "MC16, 8.5, 30000, 20.0, 10.0, 1, NONE",
        "MC17, 5.0, 40000, 20.0, 33.0, 1, INCLUSION",
        "MC18, 5.0, 40000, 20.0, 32.99, 1, NONE",
        "MC19, 4.99, 40000, 20.0, 33.0, 1, NONE",
        "MC20, 6.5, 19999.99, 50.01, 10.0, 1, RESIDENCE",
        "MC21, 6.49, 19999.99, 50.01, 10.0, 1, NONE",
        "MC22, 8.5, 30000, 50.01, 10.0, 1, NONE",
        "MC23, 6.5, 20000, 50.01, 10.0, 1, NONE",
        "MC24, 6.5, 19999.99, 50.0, 10.0, 1, NONE",
        "MC25, 5.0, 14999.99, 20.0, 10.0, 3, LARGE_FAMILY",
        "MC26, 4.99, 14999.99, 20.0, 10.0, 3, NONE",
        "MC27, 5.0, 15000, 20.0, 10.0, 3, NONE",
        "MC28, 5.0, 14999.99, 20.0, 10.0, 2, NONE"
    })
    @DisplayName("MC01, MC14–MC28: MC/DC evaluator vectors (including MC20/MC22 masking pair)")
    void mcdcEvaluatorVectors(
            String id,
            double gpa,
            BigDecimal familyIncome,
            double campusDistanceKm,
            double disabilityPercentage,
            int numberOfSiblings,
            ScholarshipCategory expected) {
        StudentProfile profile = new StudentProfile(
                gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings);
        assertEquals(expected, evaluator.evaluate(profile));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource({
        "BV09, 8.49, 18000, 80.0, 10.0, 1, RESIDENCE",
        "BV10, 8.5, 18000, 80.0, 10.0, 1, EXCELLENCE",
        "EG08, 5.5, 15000.00, 20.0, 10.0, 3, NONE",
        "EG11, 9.0, 10000, 80.0, 50.0, 4, EXCELLENCE",
        "EG12, 7.5, 10000, 80.0, 50.0, 4, INCLUSION",
        "EG13, 7.5, 10000, 80.0, 10.0, 4, RESIDENCE",
        "EG14, 9.0, 30000, 80.0, 10.0, 4, NONE",
        "EG15, 9.0, 40000, 20.0, 33.0, 1, INCLUSION",
        "EG16, 6.4999999999, 18000, 80.0, 10.0, 1, NONE"
    })
    @DisplayName("Priority overlap, BigDecimal scale, and floating-point boundary cases")
    void priorityOverlapAndEdgeCases(
            String id,
            double gpa,
            BigDecimal familyIncome,
            double campusDistanceKm,
            double disabilityPercentage,
            int numberOfSiblings,
            ScholarshipCategory expected) {
        StudentProfile profile = new StudentProfile(
                gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings);
        assertEquals(expected, evaluator.evaluate(profile));
    }

    @Test
    @DisplayName("ScholarshipCategory contains all 5 expected enum constants")
    void scholarshipCategoryValuesCount() {
        assertEquals(5, ScholarshipCategory.values().length);
    }

    @ParameterizedTest
    @EnumSource(ScholarshipCategory.class)
    @DisplayName("ScholarshipCategory metadata accessors return non-blank strings")
    void scholarshipCategoryMetadataIsNonBlank(ScholarshipCategory category) {
        assertAll(
                () -> assertNotNull(category.getDisplayName()),
                () -> assertFalse(category.getDisplayName().isBlank()),
                () -> assertNotNull(category.getDescription()),
                () -> assertFalse(category.getDescription().isBlank()),
                () -> assertNotNull(category.getBenefits()),
                () -> assertFalse(category.getBenefits().isBlank()));
    }

    @Test
    @DisplayName("ScholarshipCategory metadata matches exact domain definitions")
    void scholarshipCategoryExactMetadata() {
        assertAll(
                () -> assertEquals("Excellence Scholarship", ScholarshipCategory.EXCELLENCE.getDisplayName()),
                () -> assertEquals("Residence Scholarship", ScholarshipCategory.RESIDENCE.getDisplayName()),
                () -> assertEquals("Large Family Scholarship", ScholarshipCategory.LARGE_FAMILY.getDisplayName()),
                () -> assertEquals("Inclusion Scholarship", ScholarshipCategory.INCLUSION.getDisplayName()),
                () -> assertEquals("No Scholarship", ScholarshipCategory.NONE.getDisplayName()));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource({
        "PW01, 5.5, 40000, 80.0, 50.0, 1, INCLUSION",
        "PW02, 5.5, 17000, 20.0, 10.0, 4, NONE",
        "PW03, 9.0, 17000, 80.0, 10.0, 1, EXCELLENCE",
        "PW04, 7.5, 25000, 80.0, 50.0, 4, INCLUSION",
        "PW05, 7.5, 40000, 20.0, 10.0, 1, NONE",
        "PW06, 3.0, 17000, 20.0, 50.0, 1, NONE",
        "PW07, 9.0, 25000, 20.0, 10.0, 1, EXCELLENCE",
        "PW08, 9.0, 10000, 20.0, 50.0, 4, EXCELLENCE",
        "PW09, 9.0, 40000, 20.0, 50.0, 4, INCLUSION",
        "PW10, 3.0, 10000, 80.0, 10.0, 1, NONE",
        "PW11, 3.0, 25000, 80.0, 50.0, 4, NONE",
        "PW12, 7.5, 17000, 20.0, 50.0, 1, INCLUSION",
        "PW13, 5.5, 10000, 20.0, 10.0, 4, LARGE_FAMILY",
        "PW14, 7.5, 10000, 20.0, 10.0, 1, NONE",
        "PW15, 5.5, 25000, 20.0, 10.0, 4, NONE",
        "PW16, 3.0, 40000, 20.0, 50.0, 4, NONE"
    })
    @DisplayName("PW01–PW16: PICT pairwise positive vectors (§7.1)")
    void pairwisePositiveVectors(
            String id,
            double gpa,
            BigDecimal familyIncome,
            double campusDistanceKm,
            double disabilityPercentage,
            int numberOfSiblings,
            ScholarshipCategory expected) {
        StudentProfile profile = new StudentProfile(
                gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings);
        assertEquals(expected, evaluator.evaluate(profile));
    }

    @ParameterizedTest(name = "{0}: invalid ({1}, {2}, {3}, {4}, {5}) -> {6}")
    @CsvSource(
            nullValues = "NULL",
            value = {
                "PW17, 7.5, NULL, 20.0, 50.0, 1, familyIncome",
                "PW18, 3.0, NULL, 80.0, 10.0, 4, familyIncome",
                "PW19, NaN, 40000, 20.0, 10.0, 1, gpa",
                "PW20, 5.5, 25000, NaN, 50.0, 4, campusDistanceKm",
                "PW21, 7.5, 40000, 80.0, 101.0, 4, disabilityPercentage",
                "PW22, 5.5, 17000, 80.0, -1.0, 1, disabilityPercentage",
                "PW23, 9.0, -1000, 80.0, 50.0, 1, familyIncome",
                "PW24, 7.5, 25000, 20.0, 10.0, -1, numberOfSiblings",
                "PW25, -1.0, 10000, 20.0, 10.0, 1, gpa",
                "PW26, 3.0, 10000, 80.0, 50.0, -1, numberOfSiblings",
                "PW27, 3.0, -1000, 20.0, 10.0, 4, familyIncome",
                "PW28, -1.0, 25000, 80.0, 50.0, 1, gpa",
                "PW29, 5.5, 40000, 20.0, 10.0, -1, numberOfSiblings",
                "PW30, 11.0, 17000, 20.0, 10.0, 4, gpa",
                "PW31, 5.5, 10000, 80.0, NaN, 4, disabilityPercentage",
                "PW32, 3.0, 25000, 20.0, NaN, 1, disabilityPercentage",
                "PW33, 9.0, 40000, 20.0, -1.0, 4, disabilityPercentage",
                "PW34, 7.5, 17000, 20.0, 50.0, -1, numberOfSiblings",
                "PW35, 3.0, 40000, 20.0, 101.0, 1, disabilityPercentage",
                "PW36, 5.5, -1000, 80.0, 10.0, 1, familyIncome",
                "PW37, 3.0, 17000, 20.0, 101.0, 1, disabilityPercentage",
                "PW38, 7.5, 10000, 20.0, -1.0, 1, disabilityPercentage",
                "PW39, 9.0, 17000, 80.0, 10.0, -1, numberOfSiblings",
                "PW40, -1.0, 40000, 20.0, 50.0, 4, gpa",
                "PW41, 9.0, 25000, 80.0, 101.0, 1, disabilityPercentage",
                "PW42, NaN, 25000, 80.0, 50.0, 4, gpa",
                "PW43, 9.0, 10000, 80.0, 101.0, 1, disabilityPercentage",
                "PW44, -1.0, 17000, 80.0, 10.0, 1, gpa",
                "PW45, 9.0, 17000, NaN, 10.0, 1, campusDistanceKm",
                "PW46, 11.0, 25000, 80.0, 50.0, 1, gpa",
                "PW47, NaN, 17000, 80.0, 10.0, 1, gpa",
                "PW48, 5.5, 17000, -5.0, 10.0, 4, campusDistanceKm",
                "PW49, 11.0, 10000, 80.0, 50.0, 1, gpa",
                "PW50, 3.0, 10000, NaN, 50.0, 4, campusDistanceKm",
                "PW51, NaN, 10000, 20.0, 50.0, 1, gpa",
                "PW52, 9.0, 40000, 20.0, NaN, 1, disabilityPercentage",
                "PW53, 7.5, 40000, NaN, 50.0, 4, campusDistanceKm",
                "PW54, 5.5, NULL, 80.0, 50.0, 1, familyIncome",
                "PW55, 3.0, 10000, -5.0, 50.0, 1, campusDistanceKm",
                "PW56, 7.5, 17000, 20.0, NaN, 4, disabilityPercentage",
                "PW57, 11.0, 40000, 20.0, 50.0, 4, gpa",
                "PW58, 7.5, -1000, 20.0, 50.0, 4, familyIncome",
                "PW59, 5.5, 10000, 20.0, 101.0, 1, disabilityPercentage",
                "PW60, 9.0, 25000, -5.0, 10.0, 4, campusDistanceKm",
                "PW61, 3.0, 25000, 80.0, -1.0, 1, disabilityPercentage",
                "PW62, 7.5, 40000, -5.0, 50.0, 1, campusDistanceKm",
                "PW63, 9.0, NULL, 80.0, 50.0, 4, familyIncome"
            })
    @DisplayName("PW17–PW63: PICT pairwise negative vectors (§7.2)")
    void pairwiseNegativeVectors(
            String id,
            double gpa,
            BigDecimal familyIncome,
            double campusDistanceKm,
            double disabilityPercentage,
            int numberOfSiblings,
            String expectedField) {
        InvalidStudentProfileException ex = assertThrows(
                InvalidStudentProfileException.class,
                () -> new StudentProfile(
                        gpa, familyIncome, campusDistanceKm, disabilityPercentage, numberOfSiblings));
        assertTrue(ex.getMessage().contains(expectedField));
    }
}
