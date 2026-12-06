// AI-assisted: learning the ParameterizedTest concept from claude code

package sysc5105.quadratic;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/*
 * Combinatorial tests, 3-way.
 * Rows come from: pict src/test/resources/quadratic/ct-model.txt /o:3
 * Each row is checked by QuadraticCTOracle.
 */
class QuadraticCT3WayTest {

    @ParameterizedTest(name = "a={0}, b={1}, c={2}")
    @CsvFileSource(resources = "/quadratic/ct-3way.tsv", delimiter = '\t', numLinesToSkip = 1)
    public void row(String a, String b, String c) {
        QuadraticCTOracle.checkRow(a, b, c);
    }
}
