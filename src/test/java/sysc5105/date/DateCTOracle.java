// AI-declared: the CT model, the expected kinds and all checks in this file were written by Roger Zhang, except for PICT installed by Claude Code, also the PICT commands which are pict src/test/resources/date/ct-model.txt /o:2 > src/test/resources/date/ct-2way.tsv and pict src/test/resources/date/ct-model.txt /o:3 > src/test/resources/date/ct-3way.tsv are running by claude code

package sysc5105.date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.HashMap;
import java.util.Map;

/*
 * Shared oracle for the date combinatorial tests.
 *
 * PICT makes the rows from src/test/resources/date/ct-model.txt.
 * Each row has 5 parts: year, dash1, month, dash2, day.
 * They are joined into one input, for example 2024-02-29.
 * A value with '~' is a bad value. PICT puts at most one in a row.
 *
 *  a row with a bad value must throw an error
 *  otherwise look up how many days the month has
 *  day not above that number: the output must be day/month/year
 *  day above that number: it must throw an error
 */
final class DateCTOracle {

    // days in February for each year in the model
    private static final Map<String, Integer> FEB_DAYS = new HashMap<>();

    // days in the other months in the model
    private static final Map<String, Integer> MONTH_DAYS = new HashMap<>();

    static {
        FEB_DAYS.put("0001", 28);
        FEB_DAYS.put("2024", 29);
        FEB_DAYS.put("1900", 28);
        FEB_DAYS.put("2000", 29);

        MONTH_DAYS.put("04", 30);
        MONTH_DAYS.put("06", 30);
        MONTH_DAYS.put("09", 30);
        MONTH_DAYS.put("11", 30);
        MONTH_DAYS.put("12", 31);
    }

    // run one PICT row and check the result
    static void checkRow(String y1, String s1, String m1, String s2, String d1) {
        String year = clean(y1);
        String month = clean(m1);
        String day = clean(d1);
        String input = year + clean(s1) + month + clean(s2) + day;

        // a bad value must throw
        if (isBad(y1) || isBad(s1) || isBad(m1) || isBad(s2) || isBad(d1)) {
            try {
                DateConverter.dateConvert(input);
                fail("expected an error for " + input);
            } catch (IllegalArgumentException e) {
            }
            return;
        }

        // if the month is Feburary, then we check how many days in that year, if not, we check how many days in that month.
        int last = month.equals("02") ? FEB_DAYS.get(year) : MONTH_DAYS.get(month);

        if (Integer.parseInt(day) <= last) {
            // then we can see this is a valid date input
            assertEquals(day + "/" + month + "/" + year, DateConverter.dateConvert(input));
        } else {
            // the day does not exist in that month
            try {
                DateConverter.dateConvert(input);
                fail("expected an error for " + input);
            } catch (IllegalArgumentException e) {
            }
        }
    }

    // PICT writes bad values with a '~'
    private static boolean isBad(String s) {
        return s.startsWith("~");
    }

    // drop the '~' so only the real text is left
    private static String clean(String s) {
        return isBad(s) ? s.substring(1) : s;
    }
}
