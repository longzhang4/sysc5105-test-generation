/*
 AI-assisted: Testing design and coding are done by Roger Zhang, but there are Tool (import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

) set up by claude code.
 */

package sysc5105.date;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/*
 * Metamorphic tests for DateConverter.dateConvert(input).
 *
 * Step 1. Metamorphic relations.
 *   MR1  change the month, but is the next month with the same number of days
 *        31 days: 01 to 03 to 05 to 07 to 08 to 10 to 12 to 01
 *        30 days: 04 to 06 to 09 to 11 to 04
 *        February is skipped. Seed error to after-change error
 *   MR2  change the year, but is the next year 1900 to 2000 to 2023 to 2024 to 1900
 *        February is skipped. Seed error to after-change error
 *   MR3  add 1 to the day, day 31 is skipped
 *        Seed error to after-change error,
 *        both valid to only DD changes in the output, it is one more
 *   MR4  February only, change the year to the other year with the same leap status
 *        Seed error to after-change error,
 *        seed valid to after-change valid and only YYYY changes in the output
 *
 * Step 2. Seeds.
 *   Every year from {1900, 2000, 2023, 2024}, month from 01 to 12
 *   and day from {01, 02, 28, 29, 30, 31}
 *
 * Step 3. Comparison.
 *   Each test runs the seed and the after-change and compares the two results.
 *   
 */
class DateMTTest {

    // values used for the seeds
    private static final String[] YEARS = {"1900", "2000", "2023", "2024"};
    private static final String[] MONTHS = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
    private static final String[] DAYS = {"01", "02", "28", "29", "30", "31"};

    // every seed except February
    private static List<Object[]> seedsNoFeb() {
        List<Object[]> list = new ArrayList<>();
        for (String y : YEARS) {
            for (String m : MONTHS) {
                for (String d : DAYS) {
                    if (!m.equals("02")) {
                        list.add(new Object[] {y, m, d});
                    }
                }
            }
        }
        return list;
    }

    // every seed except day 31
    private static List<Object[]> seedsNo31() {
        List<Object[]> list = new ArrayList<>();
        for (String y : YEARS) {
            for (String m : MONTHS) {
                for (String d : DAYS) {
                    if (!d.equals("31")) {
                        list.add(new Object[] {y, m, d});
                    }
                }
            }
        }
        return list;
    }

    private static List<Object[]> seedsFeb() {
        List<Object[]> list = new ArrayList<>();
        for (String y : YEARS) {
            for (String d : DAYS) {
                list.add(new Object[] {y, "02", d});
            }
        }
        return list;
    }

    // run the converter
    private static String run(String input) {
        try {
            return DateConverter.dateConvert(input);
        } catch (IllegalArgumentException e) {
            return "ERROR";
        }
    }

    // next month with the same number of days
    private static String nextMonth(String m) {
        switch (m) {
            case "01": return "03";
            case "03": return "05";
            case "05": return "07";
            case "07": return "08";
            case "08": return "10";
            case "10": return "12";
            case "12": return "01";
            case "04": return "06";
            case "06": return "09";
            case "09": return "11";
            case "11": return "04";
            default: throw new IllegalArgumentException("unknown month " + m);
        }
    }

    // next year in the list
    private static String nextYear(String y) {
        switch (y) {
            case "1900": return "2000";
            case "2000": return "2023";
            case "2023": return "2024";
            case "2024": return "1900";
            default: throw new IllegalArgumentException("unknown year " + y);
        }
    }

    // the other year with the same leap status
    private static String sameLeapYear(String y) {
        switch (y) {
            case "1900": return "2023";
            case "2023": return "1900";
            case "2000": return "2024";
            case "2024": return "2000";
            default: throw new IllegalArgumentException("unknown year " + y);
        }
    }

    // the day after, day 31 is never used
    private static String nextDay(String d) {
        switch (d) {
            case "01": return "02";
            case "02": return "03";
            case "28": return "29";
            case "29": return "30";
            case "30": return "31";
            default: throw new IllegalArgumentException("unknown day " + d);
        }
    }

    @ParameterizedTest
    @MethodSource("seedsNoFeb")
    public void mr1(String y, String m, String d) {
        String m2 = nextMonth(m);
        String seed = run(y + "-" + m + "-" + d);
        String change = run(y + "-" + m2 + "-" + d);

        if (seed.equals("ERROR")) {
            // both months have the same days so both are errors
            assertEquals("ERROR", change);
        } else {
            // only the month changes
            assertEquals(seed.substring(0, 3) + m2 + seed.substring(5), change);
        }
    }

    @ParameterizedTest
    @MethodSource("seedsNoFeb")
    public void mr2(String y, String m, String d) {
        String y2 = nextYear(y);
        String seed = run(y + "-" + m + "-" + d);
        String change = run(y2 + "-" + m + "-" + d);

        if (seed.equals("ERROR")) {
            // the year does not matter outside February so both are errors
            assertEquals("ERROR", change);
        } else {
            // only the year changes
            assertEquals(seed.substring(0, 6) + y2, change);
        }
    }

    @ParameterizedTest
    @MethodSource("seedsNo31")
    public void mr3(String y, String m, String d) {
        String d2 = nextDay(d);
        String seed = run(y + "-" + m + "-" + d);
        String change = run(y + "-" + m + "-" + d2);

        if (seed.equals("ERROR")) {
            // the day does not exist so the day after does not exist either
            assertEquals("ERROR", change);
        } else if (!change.equals("ERROR")) {
            // only the day changes
            assertEquals(d2 + seed.substring(2), change);
        }
        // seed valid and after-change error is allowed because the seed was the last day of the month
    }

    @ParameterizedTest
    @MethodSource("seedsFeb")
    public void mr4(String y, String m, String d) {
        String y2 = sameLeapYear(y);
        String seed = run(y + "-" + m + "-" + d);
        String change = run(y2 + "-" + m + "-" + d);

        if (seed.equals("ERROR")) {
            // both years have the same February so both are errors
            assertEquals("ERROR", change);
        } else {
            // only the year changes
            assertEquals(seed.substring(0, 6) + y2, change);
        }
    }
}
