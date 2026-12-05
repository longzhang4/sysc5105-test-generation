// AI-assisted: this test class was written by Claude Code (exception granted by the author).

package sysc5105.date;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/*
 * Combinatorial tests, 3-way.
 * Rows come from: pict src/test/resources/date/ct-model.txt /o:3
 * Each row is checked by DateCTOracle.
 */
class DateCT3WayTest {

    @ParameterizedTest(name = "{0}{1}{2}{3}{4}")
    @CsvFileSource(resources = "/date/ct-3way.tsv", delimiter = '\t', numLinesToSkip = 1)
    void row(String year, String dash1, String month, String dash2, String day) {
        DateCTOracle.checkRow(year, dash1, month, dash2, day);
    }
}
