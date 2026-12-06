// AI-declared: the CT model, the expected kinds and all checks in this file were written by Roger Zhang, except for PICT installed by Claude Code, also the PICT commands which are pict src/test/resources/quadratic/ct-model.txt /o:2 > src/test/resources/quadratic/ct-2way.tsv and pict src/test/resources/quadratic/ct-model.txt /o:3 > src/test/resources/quadratic/ct-3way.tsv are running by claude code, also learned the way to create a EPS and the reason to use by Claude Code
package sysc5105.quadratic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import sysc5105.quadratic.QuadraticResult.Kind;

/*
 * Shared oracle for the combinatorial tests.
 *
 * PICT makes the rows from src/test/resources/quadratic/ct-model.txt:
 * A value with '~' is a bad value. PICT puts at most one in a row.
 *
 * a row with a bad value must throw an error otherwise the kind must match the table below 
 * and the roots must really solve the equation
 */
final class QuadraticCTOracle {

    // small error allowed when putting a root back into the equation
    private static final double EPS = 1e-9;

    // expected kind for all 27 rows with good values, key is "a b c"
    private static final Map<String, Kind> EXPECTED = new HashMap<>();

    static { // I calculated the kind of the roots by using AI (chatgpt)
        // a = -1
        put("-1 -4 -2", Kind.TWO_REAL);
        put("-1 -4 0", Kind.TWO_REAL);
        put("-1 -4 2", Kind.TWO_REAL);
        put("-1 0 -2", Kind.COMPLEX);
        put("-1 0 0", Kind.REPEATED);
        put("-1 0 2", Kind.TWO_REAL);
        put("-1 3 -2", Kind.TWO_REAL);
        put("-1 3 0", Kind.TWO_REAL);
        put("-1 3 2", Kind.TWO_REAL);
        // a = 0
        put("0 -4 -2", Kind.LINEAR);
        put("0 -4 0", Kind.LINEAR);
        put("0 -4 2", Kind.LINEAR);
        put("0 0 -2", Kind.NONE);
        put("0 0 0", Kind.INFINITE);
        put("0 0 2", Kind.NONE);
        put("0 3 -2", Kind.LINEAR);
        put("0 3 0", Kind.LINEAR);
        put("0 3 2", Kind.LINEAR);
        // a = 2
        put("2 -4 -2", Kind.TWO_REAL);
        put("2 -4 0", Kind.TWO_REAL);
        put("2 -4 2", Kind.REPEATED);
        put("2 0 -2", Kind.TWO_REAL);
        put("2 0 0", Kind.REPEATED);
        put("2 0 2", Kind.COMPLEX);
        put("2 3 -2", Kind.TWO_REAL);
        put("2 3 0", Kind.TWO_REAL);
        put("2 3 2", Kind.COMPLEX);
    }


    private static void put(String key, Kind kind) {
        EXPECTED.put(key, kind);
    }

    // run one PICT row and check the result
    static void checkRow(String a1, String b1, String c1) {
        double a = parse(a1);
        double b = parse(b1);
        double c = parse(c1);

        // a bad value must throw
        if (a1.startsWith("~") || b1.startsWith("~") || c1.startsWith("~")) {
            try {
                QuadraticSolver.solve(a, b, c);
                fail("expected an error for " + a1 + " " + b1 + " " + c1);
            } catch (IllegalArgumentException e) {
            }
            return;
        }

        QuadraticResult r = QuadraticSolver.solve(a, b, c);
        Kind kind = EXPECTED.get(a1 + " " + b1 + " " + c1);
        assertEquals(kind, r.kind);

        switch (kind) {
            case TWO_REAL:
                // two different roots, small one first, both solve the equation
                assertTrue(r.root1 < r.root2);
                assertSolves(a, b, c, r.root1);
                assertSolves(a, b, c, r.root2);
                break;
            case REPEATED:
                // one root given twice
                assertEquals(r.root1, r.root2);
                assertSolves(a, b, c, r.root1);
                break;
            case LINEAR:
                // bx + c = 0 has one root, second value is NaN
                assertSolves(a, b, c, r.root1);
                assertTrue(Double.isNaN(r.root2));
                break;
            case COMPLEX:
                // root1 is the real part, root2 the imaginary part (above 0)
                assertTrue(r.root2 > 0);
                assertSolvesComplex(a, b, c, r.root1, r.root2);
                break;
            default:
                // NONE and INFINITE give no numbers
                assertTrue(Double.isNaN(r.root1));
                assertTrue(Double.isNaN(r.root2));
        }
    }

    // PICT writes bad values with a leading '~'
    private static double parse(String s) {
        return Double.parseDouble(s.startsWith("~") ? s.substring(1) : s);
    }

    // a*x*x + b*x + c should be 0
    private static void assertSolves(double a, double b, double c, double x) {
        assertEquals(0.0, a * x * x + b * x + c, EPS);
    }

    // put x = re + im*i into the equation, both the real and imaginary parts should be 0
    private static void assertSolvesComplex(double a, double b, double c, double re, double im) {
        assertEquals(0.0, a * (re * re - im * im) + b * re + c, EPS);
        assertEquals(0.0, 2 * a * re * im + b * im, EPS);
    }
}
