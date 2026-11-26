// AI-assisted: whole class (enum, fields, constructor; no logic) written by Claude Code, accepted by the author (Roger Zhang)
package sysc5105.quadratic;

public class QuadraticResult {

    public enum Kind { TWO_REAL, REPEATED, COMPLEX, LINEAR, INFINITE, NONE }

    public final Kind kind;
    public final double root1;
    public final double root2;

    public QuadraticResult(Kind kind, double root1, double root2) {
        this.kind = kind;
        this.root1 = root1;
        this.root2 = root2;
    }
}
