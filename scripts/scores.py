# AI-assisted: this measurement script was written by Claude Code. It only runs the existing tests, JaCoCo and PIT and records the scores, it has no test inputs or expected outputs.
"""
Measures branch coverage (JaCoCo) and mutation score (PIT DEFAULTS and ALL) for every test suite.

Usage (from the project root, with JDK 11):
    python3 scripts/scores.py OUTPUT_FOLDER

Writes in OUTPUT_FOLDER:
    scores-summary.csv  one line per test suite
    jacoco/             the JaCoCo csv of each suite
    pit/                the PIT mutations csv of each suite and mutator set
"""

import csv
import os
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET

# test suites: program, technique, test classes (several are joined with commas)
SUITES = [
    ("quadratic", "CP", "sysc5105.quadratic.QuadraticCPTest"),
    ("quadratic", "CT 2-way", "sysc5105.quadratic.QuadraticCT2WayTest"),
    ("quadratic", "CT 3-way", "sysc5105.quadratic.QuadraticCT3WayTest"),
    ("quadratic", "MT", "sysc5105.quadratic.QuadraticMTTest"),
    ("date", "CP", "sysc5105.date.DateConverterCPTest"),
    ("date", "CT 2-way", "sysc5105.date.DateCT2WayTest"),
    ("date", "CT 3-way", "sysc5105.date.DateCT3WayTest"),
    ("date", "MT", "sysc5105.date.DateMTTest"),
    ("quadratic", "all combined", "sysc5105.quadratic.QuadraticCPTest,sysc5105.quadratic.QuadraticCT2WayTest,"
                                  "sysc5105.quadratic.QuadraticCT3WayTest,sysc5105.quadratic.QuadraticMTTest"),
    ("date", "all combined", "sysc5105.date.DateConverterCPTest,sysc5105.date.DateCT2WayTest,"
                             "sysc5105.date.DateCT3WayTest,sysc5105.date.DateMTTest"),
]

# class under test for each program, as JaCoCo names it
CLASS_UNDER_TEST = {"quadratic": "QuadraticSolver", "date": "DateConverter"}

# PIT statuses that count as a detected mutant
DETECTED = {"KILLED", "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR"}


# run the tests with JaCoCo and return (tests, branches covered, branches total)
def coverage(program, test_class, out):
    subprocess.run(["./mvnw", "-q", "clean", "test", "-Dtest=" + test_class],
                   check=True, stdout=subprocess.DEVNULL)
    tests = 0
    for cls in test_class.split(","):
        tests += int(ET.parse("target/surefire-reports/TEST-" + cls + ".xml").getroot().get("tests"))

    name = file_name(program, test_class)
    shutil.copy("target/site/jacoco/jacoco.csv", os.path.join(out, "jacoco", name + ".csv"))

    with open("target/site/jacoco/jacoco.csv") as f:
        for row in csv.DictReader(f):
            if row["CLASS"] == CLASS_UNDER_TEST[program]:
                missed = int(row["BRANCH_MISSED"])
                covered = int(row["BRANCH_COVERED"])
                return tests, covered, missed + covered
    raise RuntimeError("class not found in jacoco.csv: " + CLASS_UNDER_TEST[program])


# run PIT with one mutator set and return (detected, total)
def mutation(program, test_class, mutators, out):
    subprocess.run(["./mvnw", "-q", "org.pitest:pitest-maven:mutationCoverage",
                    "-DtargetClasses=sysc5105." + program + ".*",
                    "-DtargetTests=" + test_class,
                    "-DoutputFormats=CSV",
                    "-Dmutators=" + mutators],
                   check=True, stdout=subprocess.DEVNULL)

    name = file_name(program, test_class) + "-" + mutators
    shutil.copy("target/pit-reports/mutations.csv", os.path.join(out, "pit", name + ".csv"))

    detected = 0
    total = 0
    with open("target/pit-reports/mutations.csv") as f:
        for row in csv.reader(f):
            # the 6th column is the status
            total += 1
            if row[5] in DETECTED:
                detected += 1
    return detected, total


# short file name, for example quadratic-QuadraticMTTest, or quadratic-all for several classes
def file_name(program, test_class):
    if "," in test_class:
        return program + "-all"
    return program + "-" + test_class.split(".")[-1]


def percent(part, whole):
    return "%.1f" % (100.0 * part / whole)


def main():
    if len(sys.argv) != 2:
        print("usage: python3 scripts/scores.py OUTPUT_FOLDER")
        sys.exit(1)
    out = sys.argv[1]
    os.makedirs(os.path.join(out, "jacoco"), exist_ok=True)
    os.makedirs(os.path.join(out, "pit"), exist_ok=True)

    rows = []
    for program, technique, cls in SUITES:
        print("measuring", program, technique)
        tests, b_cov, b_all = coverage(program, cls, out)
        d_kill, d_all = mutation(program, cls, "DEFAULTS", out)
        a_kill, a_all = mutation(program, cls, "ALL", out)
        rows.append([program, technique, tests,
                     b_cov, b_all, percent(b_cov, b_all),
                     d_kill, d_all, percent(d_kill, d_all),
                     a_kill, a_all, percent(a_kill, a_all)])

    with open(os.path.join(out, "scores-summary.csv"), "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(["program", "technique", "tests",
                    "branches_covered", "branches_total", "branch_pct",
                    "pit_default_killed", "pit_default_total", "pit_default_pct",
                    "pit_all_killed", "pit_all_total", "pit_all_pct"])
        w.writerows(rows)

    print("%-10s %-13s %6s %10s %14s %14s" % ("program", "technique", "tests", "branches", "PIT default", "PIT all"))
    for r in rows:
        print("%-10s %-13s %6s %10s %14s %14s" % (r[0], r[1], r[2],
              "%s/%s" % (r[3], r[4]), "%s/%s" % (r[6], r[7]), "%s/%s" % (r[9], r[10])))
    print("written to", out)


if __name__ == "__main__":
    main()
