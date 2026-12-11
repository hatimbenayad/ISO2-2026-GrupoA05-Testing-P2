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
}
