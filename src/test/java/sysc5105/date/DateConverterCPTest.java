// AI-assisted: Testing design and coding are done by Roger Zhang, but there are Tool (import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.assertEquals; import static org.junit.jupiter.api.Assertions.assertThrows;) set up by claude code.

package sysc5105.date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/*
 * Category-partition tests for DateConverter.dateConvert(input).
 *
 * Step 1.
 *   A. Is the input null?                          yes [Error] / no
 *   B. Is the length 10?                           yes / no [Error]
 *   C. Are year, month and day all digits?         yes / year, month or
 *                                                  day has a non-digit [Error]
 *   D. Are both separators '-'?                    yes / 5th or 8th char wrong [Error]
 *   E. What kind of year?                          0000 [Error] / not divisible by 4 /
 *                                                  divisible by 400 [if Feb] /
 *                                                  divisible by 4, not by 100 [if Feb] /
 *                                                  divisible by 100, not by 400 [if Feb]
 *   F. What kind of month?                         00 [Error] / 13 or more [Error] /
 *                                                  February [Feb] / 30 days / 31 days
 *   G. What is the day number?                     00 [Error] / middle of the month /
 *                                                  equal to the days in that month /
 *                                                  one more than the days in that month
 *
 * Step 2. Constraints.
 *   - An Error block always throws, whatever the other answers are,
 *     so it is not combined. Each one gets one test, with the other
 *     answers taken from 2023-07-15.
 *   - The kind of year only matters in February, so the special years
 *     are marked [if Feb]. Other months only use the normal year 2023.
 *
 *
 * Step 3. All combinations of E, F and G after the constraints.
 *   A, B, C and D have only one good block each, so only E, F and G
 *   make combinations.
 *   31-day and 30-day months: 2 x 3 = 6 frames      c1 - c6
 *   February: 4 kinds of year x 3 day numbers = 12  c7 - c18
 *   Error blocks, one each                          e1 - e11
 *
 *   frame  month    year kind         day        input        expected
 *   c1     31 days  normal            middle     2023-07-15   15/07/2023
 *   c2     31 days  normal            last       2023-07-31   31/07/2023
 *   c3     31 days  normal            last + 1   2023-07-32   error
 *   c4     30 days  normal            middle     2023-04-15   15/04/2023
 *   c5     30 days  normal            last       2023-04-30   30/04/2023
 *   c6     30 days  normal            last + 1   2023-04-31   error
 *   c7     Feb      not by 4          middle     2023-02-15   15/02/2023
 *   c8     Feb      not by 4          last       2023-02-28   28/02/2023
 *   c9     Feb      not by 4          last + 1   2023-02-29   error
 *   c10    Feb      by 400            middle     2000-02-15   15/02/2000
 *   c11    Feb      by 400            last       2000-02-29   29/02/2000
 *   c12    Feb      by 400            last + 1   2000-02-30   error
 *   c13    Feb      by 4, not 100     middle     2024-02-15   15/02/2024
 *   c14    Feb      by 4, not 100     last       2024-02-29   29/02/2024
 *   c15    Feb      by 4, not 100     last + 1   2024-02-30   error
 *   c16    Feb      by 100, not 400   middle     1900-02-15   15/02/1900
 *   c17    Feb      by 100, not 400   last       1900-02-28   28/02/1900
 *   c18    Feb      by 100, not 400   last + 1   1900-02-29   error
 *
 * Step 4. Check the edges.
 *   bv1       length 11 
 *   bv2, bv3  year 0001 and 9999
 *   bv4, bv5  month 01 and 12
 *   bv6       day 01
 *   bv7-bv9   day 31 in June, September and November. The code checks
 *             months 4, 6, 9 and 11 one by one, so each 30-day month
 *             gets one test (c6 is April).
 */

class DateConverterCPTest {

    // check that a good input gives the expected output
    private static void ok(String input, String expected) {
        assertEquals(expected, DateConverter.dateConvert(input));
    }

    // check that a bad input throws an error
    private static void bad(String input) {
        assertThrows(IllegalArgumentException.class, () -> DateConverter.dateConvert(input));
    }


    @Test
    void c1() {
        // 31-day month, middle day
        ok("2023-07-15", "15/07/2023");
    }

    @Test
    void c2() {
        // 31-day month, last day
        ok("2023-07-31", "31/07/2023");
    }

    @Test
    void c3() {
        // 31-day month, one day too many
        bad("2023-07-32");
    }

    @Test
    void c4() {
        // 30-day month, middle day
        ok("2023-04-15", "15/04/2023");
    }

    @Test
    void c5() {
        // 30-day month, last day
        ok("2023-04-30", "30/04/2023");
    }

    @Test
    void c6() {
        // 30-day month, one day too many
        bad("2023-04-31");
    }


    @Test
    void c7() {
        // normal year, middle day
        ok("2023-02-15", "15/02/2023");
    }

    @Test
    void c8() {
        // normal year, last day is 28
        ok("2023-02-28", "28/02/2023");
    }

    @Test
    void c9() {
        // normal year, no Feb 29
        bad("2023-02-29");
    }

    @Test
    void c10() {
        // 2000 is divisible by 400, middle day
        ok("2000-02-15", "15/02/2000");
    }

    @Test
    void c11() {
        // 2000 is a leap year, last day is 29
        ok("2000-02-29", "29/02/2000");
    }

    @Test
    void c12() {
        // 2000 is a leap year, no Feb 30
        bad("2000-02-30");
    }

    @Test
    void c13() {
        // 2024 is divisible by 4 and not by 100, middle day
        ok("2024-02-15", "15/02/2024");
    }

    @Test
    void c14() {
        // 2024 is a leap year, last day is 29
        ok("2024-02-29", "29/02/2024");
    }

    @Test
    void c15() {
        // 2024 is a leap year, no Feb 30
        bad("2024-02-30");
    }

    @Test
    void c16() {
        // 1900 is divisible by 100 but not by 400, middle day
        ok("1900-02-15", "15/02/1900");
    }

    @Test
    void c17() {
        // 1900 is not a leap year, last day is 28
        ok("1900-02-28", "28/02/1900");
    }

    @Test
    void c18() {
        // 1900 is not a leap year, no Feb 29
        bad("1900-02-29");
    }


    @Test
    void e1() {
        // null input
        bad(null);
    }

    @Test
    void e2() {
        // only 9 characters
        bad("2023-7-15");
    }

    @Test
    void e3() {
        // letter in the year
        bad("20a3-07-15");
    }

    @Test
    void e4() {
        // letter in the month
        bad("2023-0a-15");
    }

    @Test
    void e5() {
        // letter in the day
        bad("2023-07-1a");
    }

    @Test
    void e6() {
        // wrong first separator
        bad("2023/07-15");
    }

    @Test
    void e7() {
        // wrong second separator
        bad("2023-07/15");
    }

    @Test
    void e8() {
        // year 0000 is not allowed
        bad("0000-07-15");
    }

    @Test
    void e9() {
        // month 00
        bad("2023-00-15");
    }

    @Test
    void e10() {
        // month 13
        bad("2023-13-15");
    }

    @Test
    void e11() {
        // day 00
        bad("2023-07-00");
    }


    @Test
    void bv1() {
        // 11 characters
        bad("2023-07-155");
    }

    @Test
    void bv2() {
        // smallest year
        ok("0001-07-15", "15/07/0001");
    }

    @Test
    void bv3() {
        // largest year
        ok("9999-07-15", "15/07/9999");
    }

    @Test
    void bv4() {
        // first month
        ok("2023-01-15", "15/01/2023");
    }

    @Test
    void bv5() {
        // last month
        ok("2023-12-15", "15/12/2023");
    }

    @Test
    void bv6() {
        // first day
        ok("2023-07-01", "01/07/2023");
    }

    @Test
    void bv7() {
        // June has only 30 days
        bad("2023-06-31");
    }

    @Test
    void bv8() {
        // September has only 30 days
        bad("2023-09-31");
    }

    @Test
    void bv9() {
        // November has only 30 days
        bad("2023-11-31");
    }
}
