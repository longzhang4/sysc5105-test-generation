/*
 AI-assisted: Testing design and coding are done by Roger Zhang, but there are Tool (import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
private static final double EPS = 1e-9;
) set up by claude code.

Learned the way of using MethodSource from claude code

 */

package sysc5105.quadratic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/*
 * Metamorphic tests for QuadraticSolver.solve(a, b, c).
 *
 * Step 1. Metamorphic relations.
 *   MR1  (a, b, c) to (k*a, k*b, k*c), k = 2
 *        the roots do not change
 *   MR2  (a, b, c) to (a, -b, c)
 *        every root changes sign, for complex roots only the real part
 *   MR3  (a, b, c) to (a, s*b, s*s*c), s = 2
 *        every root is multiplied by s
 *
 * Step 2. Seeds.
 *   Every a, b and c from {-3, -1, 0, 1, 2}, so 5 x 5 x 5 = 125 seeds.
 *
 * Step 3. Comparison.
 *   Each test solves the seed and the seed after the change and compares the two results.
 *   MR1: 125 tests, MR2: 125 tests, MR3: 125 tests.
 */
class QuadraticMTTest {

    // small error allowed when comparing two roots (set up by claude code)
    private static final double EPS = 1e-9;

    // values used for a, b and c in the seeds
    private static final double[] VALUES = {-3, -1, 0, 1, 2};

    // all 125 seeds
    private static List<Object[]> seeds() {
        List<Object[]> list = new ArrayList<>();
        for (double a : VALUES) {
            for (double b : VALUES) {
                for (double c : VALUES) {
                    list.add(new Object[] {a, b, c});
                }
            }
        }
        return list;
    }

    // every seed with k = 2
    private static List<Object[]> seedsWithK() {
        List<Object[]> list = new ArrayList<>();
        for (double a : VALUES) {
            for (double b : VALUES) {
                for (double c : VALUES) {
                    list.add(new Object[] {a, b, c, 2.0});
                }
            }
        }
        return list;
    }

    // every seed with s = 2
    private static List<Object[]> seedsWithS() {
        List<Object[]> list = new ArrayList<>();
        for (double a : VALUES) {
            for (double b : VALUES) {
                for (double c : VALUES) {
                    list.add(new Object[] {a, b, c, 2.0});
                }
            }
        }
        return list;
    }

    @ParameterizedTest
    @MethodSource("seedsWithK")
    public void mr1(double a, double b, double c, double k) {
        QuadraticResult seed = QuadraticSolver.solve(a, b, c);
        QuadraticResult follow = QuadraticSolver.solve(k * a, k * b, k * c);

        assertEquals(seed.kind, follow.kind);
        // both numbers stay the same (NaN stays NaN)
        assertEquals(seed.root1, follow.root1, EPS);
        assertEquals(seed.root2, follow.root2, EPS);
    }

    @ParameterizedTest
    @MethodSource("seeds")
    public void mr2(double a, double b, double c) {
        QuadraticResult seed = QuadraticSolver.solve(a, b, c);
        QuadraticResult follow = QuadraticSolver.solve(a, -b, c);

        assertEquals(seed.kind, follow.kind);

        switch (seed.kind) {
            case TWO_REAL:
                // the roots change sign, so the small one and the big one swap
                assertEquals(-seed.root2, follow.root1, EPS);
                assertEquals(-seed.root1, follow.root2, EPS);
                break;
            case REPEATED:
                // the one root changes sign
                assertEquals(-seed.root1, follow.root1, EPS);
                assertEquals(-seed.root2, follow.root2, EPS);
                break;
            case COMPLEX:
                // real part changes sign, imaginary part stays the same
                assertEquals(-seed.root1, follow.root1, EPS);
                assertEquals(seed.root2, follow.root2, EPS);
                break;
            case LINEAR:
                // the one root changes sign, the second value is still NaN
                assertEquals(-seed.root1, follow.root1, EPS);
                assertTrue(Double.isNaN(follow.root2));
                break;
            default:
                // NONE and INFINITE give no numbers
                assertTrue(Double.isNaN(follow.root1));
                assertTrue(Double.isNaN(follow.root2));
        }
    }

    @ParameterizedTest
    @MethodSource("seedsWithS")
    public void mr3(double a, double b, double c, double s) {
        QuadraticResult seed = QuadraticSolver.solve(a, b, c);
        QuadraticResult follow = QuadraticSolver.solve(a, s * b, s * s * c);

        assertEquals(seed.kind, follow.kind);

        switch (seed.kind) {
            case TWO_REAL:
            case REPEATED:
            case COMPLEX:
                // both numbers are multiplied by s
                assertEquals(seed.root1 * s, follow.root1, EPS);
                assertEquals(seed.root2 * s, follow.root2, EPS);
                break;
            case LINEAR:
                // the one root is multiplied by s, the second value is still NaN
                assertEquals(seed.root1 * s, follow.root1, EPS);
                assertTrue(Double.isNaN(follow.root2));
                break;
            default:
                // NONE and INFINITE give no numbers
                assertTrue(Double.isNaN(follow.root1));
                assertTrue(Double.isNaN(follow.root2));
        }
    }
}
