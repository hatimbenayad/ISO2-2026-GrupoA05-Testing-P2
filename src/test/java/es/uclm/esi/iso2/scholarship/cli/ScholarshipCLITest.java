package es.uclm.esi.iso2.scholarship.cli;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uclm.esi.iso2.scholarship.ScholarshipCategory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for {@link ScholarshipCLI}: {@code System.in} and {@code System.out} are redirected for each test and
 * restored afterwards, so the console runner is exercised end to end without a terminal.
 */
class ScholarshipCLITest {

    private static final String GPA_PROMPT = "Enter GPA (0-10): ";
    private static final String INCOME_PROMPT =
            "Enter annual family income in EUR (no thousands separators, e.g. 18000): ";
    private static final String DISTANCE_PROMPT = "Enter distance to campus (km): ";
    private static final String DISABILITY_PROMPT = "Enter disability percentage (0-100): ";
    private static final String SIBLINGS_PROMPT = "Enter number of siblings: ";

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream output;

    @BeforeEach
    void redirectConsole() {
        originalIn = System.in;
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    /** Runs the CLI with the given lines as keyboard input and returns everything it printed. */
    private String run(String... lines) {
        String input = lines.length == 0 ? "" : String.join("\n", lines) + "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        ScholarshipCLI.main(new String[0]);
        return output.toString(StandardCharsets.UTF_8);
    }

    private static void assertShowsCategory(String printed, ScholarshipCategory category) {
        assertAll(
                () -> assertTrue(printed.contains("Category: " + category.getDisplayName()), printed),
                () -> assertTrue(printed.contains("Description: " + category.getDescription()), printed),
                () -> assertTrue(printed.contains("Benefits: " + category.getBenefits()), printed));
    }

    private static int count(String text, String part) {
        int n = 0;
        for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + part.length())) {
            n++;
        }
        return n;
    }

    @ParameterizedTest(name = "{0}, {1}, {2}, {3}, {4} -> {5}")
    @CsvSource({
        "9.0, 25000, 20, 0, 1, EXCELLENCE",
        "6.0, 40000, 10, 45, 0, INCLUSION",
        "7.5, 18000, 80, 10, 1, RESIDENCE",
        "6.0, 12000, 10, 0, 3, LARGE_FAMILY",
        "5.0, 40000, 20, 10, 1, NONE"
    })
    @DisplayName("CLI-01: a valid profile prints the category, its description and its benefits")
    void validProfilePrintsEveryCategory(
            String gpa, String income, String distance, String disability, String siblings,
            ScholarshipCategory expected) {
        String printed = run(gpa, income, distance, disability, siblings);

        assertShowsCategory(printed, expected);
        assertFalse(printed.contains("Invalid"), printed);
    }

    @Test
    @DisplayName("CLI-02: the five values are asked for in order, once each")
    void promptsInOrder() {
        String printed = run("9.0", "25000", "20", "0", "1");

        int gpa = printed.indexOf(GPA_PROMPT);
        int income = printed.indexOf(INCOME_PROMPT);
        int distance = printed.indexOf(DISTANCE_PROMPT);
        int disability = printed.indexOf(DISABILITY_PROMPT);
        int siblings = printed.indexOf(SIBLINGS_PROMPT);
        assertAll(
                () -> assertTrue(gpa >= 0 && gpa < income && income < distance && distance < disability
                        && disability < siblings, printed),
                () -> assertEquals(1, count(printed, GPA_PROMPT)),
                () -> assertEquals(1, count(printed, SIBLINGS_PROMPT)));
    }

    @Test
    @DisplayName("CLI-03: decimal commas and surrounding spaces are accepted")
    void acceptsDecimalCommaAndSpaces() {
        String printed = run("  8,5 ", " 29999,99 ", "20,5", "0,0", " 1 ");

        assertShowsCategory(printed, ScholarshipCategory.EXCELLENCE);
    }

    @Test
    @DisplayName("CLI-04: a non-numeric GPA, distance or disability is asked for again")
    void reasksInvalidDecimal() {
        String printed = run("abc", "9.0", "25000", "far", "20", "", "0", "1");

        assertAll(
                () -> assertEquals(3, count(printed, "Invalid number. Please enter a valid decimal value.")),
                () -> assertEquals(2, count(printed, GPA_PROMPT)),
                () -> assertEquals(2, count(printed, DISTANCE_PROMPT)),
                () -> assertEquals(2, count(printed, DISABILITY_PROMPT)),
                () -> assertShowsCategory(printed, ScholarshipCategory.EXCELLENCE));
    }

    @Test
    @DisplayName("CLI-05: an income with thousands separators is asked for again")
    void reasksInvalidIncome() {
        String printed = run("9.0", "25.000,50", "25000", "20", "0", "1");

        assertAll(
                () -> assertEquals(1, count(printed, "Invalid number. Please enter a valid family income.")),
                () -> assertEquals(2, count(printed, INCOME_PROMPT)),
                () -> assertShowsCategory(printed, ScholarshipCategory.EXCELLENCE));
    }

    @Test
    @DisplayName("CLI-06: a decimal or non-numeric number of siblings is asked for again")
    void reasksInvalidSiblings() {
        String printed = run("6.0", "12000", "10", "0", "2.5", "three", "3");

        assertAll(
                () -> assertEquals(2, count(printed, "Invalid number. Please enter a whole number of siblings.")),
                () -> assertEquals(3, count(printed, SIBLINGS_PROMPT)),
                () -> assertShowsCategory(printed, ScholarshipCategory.LARGE_FAMILY));
    }

    @Test
    @DisplayName("CLI-07: an invalid profile is reported and the whole profile is asked for again")
    void invalidProfileRestarts() {
        String printed = run("11", "25000", "20", "0", "1", "9.0", "25000", "20", "0", "1");

        assertAll(
                () -> assertTrue(printed.contains("Invalid data: gpa must be finite and in [0.0, 10.0]: 11.0"),
                        printed),
                () -> assertEquals(2, count(printed, GPA_PROMPT)),
                () -> assertEquals(2, count(printed, SIBLINGS_PROMPT)),
                () -> assertShowsCategory(printed, ScholarshipCategory.EXCELLENCE));
    }

    @ParameterizedTest(name = "{0} line(s) given")
    @ValueSource(ints = {0, 1, 2, 3, 4})
    @DisplayName("CLI-08: the CLI stops without a result when the input ends at any question")
    void stopsWhenInputEnds(int givenLines) {
        String[] lines = Arrays.copyOf(new String[] {"9.0", "25000", "20", "0"}, givenLines);

        String printed = run(lines);

        assertAll(
                () -> assertTrue(printed.contains("Input ended. Exiting."), printed),
                () -> assertFalse(printed.contains("Category:"), printed));
    }

    @Test
    @DisplayName("CLI-09: the input ending after an invalid profile stops without a result")
    void stopsAfterInvalidProfileWhenInputEnds() {
        String printed = run("5.0", "-1", "20", "0", "1");

        assertAll(
                () -> assertTrue(printed.contains("Invalid data: familyIncome must be greater than or equal to 0"),
                        printed),
                () -> assertTrue(printed.contains("Input ended. Exiting."), printed),
                () -> assertFalse(printed.contains("Category:"), printed));
    }

    @Test
    @DisplayName("CLI-10: the console runner can be created")
    void canBeCreated() {
        assertNotNull(new ScholarshipCLI());
    }
}
