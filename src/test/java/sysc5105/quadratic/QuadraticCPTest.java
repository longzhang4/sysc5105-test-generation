// AI-assisted: Testing design and coding are done by Roger Zhang, but there are Tool (import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.assertEquals; import static org.junit.jupiter.api.Assertions.fail; import static org.junit.jupiter.api.Assertions.assertTrue;) set up by claude code.

package sysc5105.quadratic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import sysc5105.quadratic.QuadraticResult.Kind;

/*
 * Category-partition tests for QuadraticSolver.solve(a, b, c).
 *
 *
 * Step 1. 
 *   A. Is a positive, negative or zero?
 *      Zero means it is not a quadratic. Negative flips the order the
 *      formula gives the roots in, so the solver has to sort them.
 *   B. Is b zero?
 *   C. Is c zero, the same sign as a, or the opposite sign?
 *      If a is zero, a has no sign, so we only ask is c zero or not.
 *   D. How many roots? Two different, two equal, or no real roots.
 *      If a is zero, the solver skips this, so we skip it too.
 *   Bad numbers always throw an error, so a, b and c
 *   each get one test on their own.
 *
 * Step 2. 
 *   - If a is zero, D is skipped and C is only zero or not zero.
 *   - If c is zero or has the opposite sign to a, d = b*b - 4*a*c is
 *     always above 0 (except b = c = 0, which gives d = 0).
 *   - So no real roots only happens when c has the same sign as a.
 *
 * Step 3. Pick the BCC.
 *   Start from the most normal case, f0: a > 0, b != 0, c opposite to a,
 *   two different roots. Then change one answer at a time, so each test
 *   checks one new thing. If a change makes an impossible case, change
 *   the other answers as little as possible, and pick a case that is not
 *   tested yet. 
 *
 *   test  changed from f0                      expected
 *   f0    nothing, base case                   TWO_REAL
 *   f1    a < 0                                TWO_REAL, still sorted
 *   f2    a = 0 (C and D adjusted)             LINEAR
 *   f3    b = 0                                TWO_REAL, roots x and -x
 *   f4    c = 0                                TWO_REAL, one root is 0
 *   f5    c same sign as a                     TWO_REAL
 *   f6    c not zero with a = b = 0            NONE
 *   f7    two equal roots (C adjusted)         REPEATED
 *   f8    no real roots (C adjusted)           COMPLEX
 *   f9    D skipped, a = b = c = 0             INFINITE
 *
 * Step 4. Check the edges.
 *   bv1, bv2  d just above and just below 0 (f7 is d = 0 itself)
 *   bv3       a just above 0 (a = 0 would make it linear)
 *   bv4       a = -0.0, which should count as 0

    And also check the validity of the inputs of a, b and c.
 *
 */

class QuadraticCPTest {

    // check that the result kind and both values match the expected ones
    private static void check(QuadraticResult r, Kind kind, double root1, double root2) {
        assertEquals(kind, r.kind);
        assertEquals(root1, r.root1);
        assertEquals(root2, r.root2);
    }

    @Test
    void f0() {
        // base case: 2x^2 - 2x - 12 = 2(x + 2)(x - 3)
        check(QuadraticSolver.solve(2, -2, -12), Kind.TWO_REAL, -2, 3);
    }

    @Test
    void f1() {
        // same roots as f0 but a < 0, the formula gives 3 first, solver must sort
        check(QuadraticSolver.solve(-2, 2, 12), Kind.TWO_REAL, -2, 3);
    }

    @Test
    void f2() {
        // a = 0, so it is just 4x - 8 = 0
        check(QuadraticSolver.solve(0, 4, -8), Kind.LINEAR, 2, Double.NaN);
    }

    @Test
    void f3() {
        // b = 0: 2x^2 - 8 = 0, roots are -2 and 2
        check(QuadraticSolver.solve(2, 0, -8), Kind.TWO_REAL, -2, 2);
    }

    @Test
    void f4() {
        // c = 0: 2x^2 - 6x = 2x(x - 3), one root is 0
        check(QuadraticSolver.solve(2, -6, 0), Kind.TWO_REAL, 0, 3);
    }

    @Test
    void f5() {
        // c same sign as a, still two roots: 2(x - 2)(x - 3)
        check(QuadraticSolver.solve(2, -10, 12), Kind.TWO_REAL, 2, 3);
    }

    @Test
    void f6() {
        // a = b = 0 and c = 5, so 5 = 0, no solution
        QuadraticResult r = QuadraticSolver.solve(0, 0, 5);
        assertEquals(Kind.NONE, r.kind);
        assertTrue(Double.isNaN(r.root1));
        assertTrue(Double.isNaN(r.root2));
    }

    @Test
    void f7() {
        // two equal roots: 2(x - 2)^2
        check(QuadraticSolver.solve(2, -8, 8), Kind.REPEATED, 2, 2);
    }

    @Test
    void f8() {
        // no real roots: 2x^2 - 4x + 10, roots are 1 + 2i and 1 - 2i
        check(QuadraticSolver.solve(2, -4, 10), Kind.COMPLEX, 1, 2);
    }

    @Test
    void f9() {
        // all zero, so 0 = 0 and every x works
        QuadraticResult r = QuadraticSolver.solve(0, 0, 0);
        assertEquals(Kind.INFINITE, r.kind);
        assertTrue(Double.isNaN(r.root1));
        assertTrue(Double.isNaN(r.root2));
    }

    @Test
    void e1() {
        // a is NaN
        try {
            QuadraticSolver.solve(Double.NaN, 1, 1);
            fail("expected an error for a = NaN");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    void e2() {
        // b is infinity
        try {
            QuadraticSolver.solve(1, Double.POSITIVE_INFINITY, 1);
            fail("expected an error for b = Infinity");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    void e3() {
        // c is minus infinity
        try {
            QuadraticSolver.solve(1, 1, Double.NEGATIVE_INFINITY);
            fail("expected an error for c = -Infinity");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    void bv1() {
        // c = 3.125 would give d = 0, c = 3 gives d = 1, roots 1 and 1.5
        check(QuadraticSolver.solve(2, -5, 3), Kind.TWO_REAL, 1, 1.5);
    }

    @Test
    void bv2() {
        // c = 3.25 gives d = -1, roots 1.25 + 0.25i and 1.25 - 0.25i
        check(QuadraticSolver.solve(2, -5, 3.25), Kind.COMPLEX, 1.25, 0.25);
    }

    @Test
    void bv3() {
        // a = 0 would make it linear, a = 0.125 gives d = 0 and root -4
        check(QuadraticSolver.solve(0.125, 1, 2), Kind.REPEATED, -4, -4);
    }

    @Test
    void bv4() {
        // -0.0 counts as 0, so it is just 2x - 4 = 0
        check(QuadraticSolver.solve(-0.0, 2, -4), Kind.LINEAR, 2, Double.NaN);
    }
}
