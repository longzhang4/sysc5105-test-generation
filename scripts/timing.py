# AI-assisted: this timing script was written by Claude Code. It only runs the existing tests and PICT and records the time, it has no test inputs or expected outputs.
"""
Measures the execution time of every test suite and of the PICT generation.

Usage (from the project root, with JDK 11):
    python3 scripts/timing.py RUNS OUTPUT_FOLDER

Writes two files in OUTPUT_FOLDER:
    timing-raw.csv      one line per run
    timing-summary.csv  mean, standard deviation, min and max for each suite
"""

import csv
import os
import statistics
import subprocess
import sys
import time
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

# PICT runs: program, technique, model file, order
PICT_RUNS = [
    ("quadratic", "PICT 2-way", "src/test/resources/quadratic/ct-model.txt", "2"),
    ("quadratic", "PICT 3-way", "src/test/resources/quadratic/ct-model.txt", "3"),
    ("date", "PICT 2-way", "src/test/resources/date/ct-model.txt", "2"),
    ("date", "PICT 3-way", "src/test/resources/date/ct-model.txt", "3"),
]


# run the test classes and add up their times from the surefire reports
def time_suite(test_classes):
    subprocess.run(
        ["./mvnw", "-q", "test", "-Dtest=" + test_classes, "-Djacoco.skip=true"],
        check=True, stdout=subprocess.DEVNULL,
    )
    total = 0.0
    for cls in test_classes.split(","):
        report = "target/surefire-reports/TEST-" + cls + ".xml"
        total += float(ET.parse(report).getroot().get("time"))
    return total


# run PICT once and measure the wall-clock time, the output is thrown away
def time_pict(model, order):
    start = time.perf_counter()
    subprocess.run(["pict", model, "/o:" + order], check=True, stdout=subprocess.DEVNULL)
    return time.perf_counter() - start


def main():
    if len(sys.argv) != 3:
        print("usage: python3 scripts/timing.py RUNS OUTPUT_FOLDER")
        sys.exit(1)
    runs = int(sys.argv[1])
    out = sys.argv[2]
    if runs < 2:
        print("RUNS must be at least 2 to get a standard deviation")
        sys.exit(1)
    os.makedirs(out, exist_ok=True)

    # compile once so the first run is not slower
    subprocess.run(["./mvnw", "-q", "test-compile"], check=True, stdout=subprocess.DEVNULL)

    # times[(program, technique)] = list of seconds
    times = {}
    for p, t, _ in SUITES:
        times[(p, t)] = []
    for p, t, _, _ in PICT_RUNS:
        times[(p, t)] = []

    # each round runs every suite once, so slow-downs spread over all suites
    for i in range(1, runs + 1):
        print("round", i, "of", runs)
        for p, t, cls in SUITES:
            times[(p, t)].append(time_suite(cls))
        for p, t, model, order in PICT_RUNS:
            times[(p, t)].append(time_pict(model, order))

    with open(os.path.join(out, "timing-raw.csv"), "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(["program", "technique", "run", "seconds"])
        for (p, t), values in times.items():
            for i, s in enumerate(values, start=1):
                w.writerow([p, t, i, "%.4f" % s])

    with open(os.path.join(out, "timing-summary.csv"), "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(["program", "technique", "runs", "mean", "stdev", "min", "max"])
        print("%-10s %-13s %8s %8s %8s %8s" % ("program", "technique", "mean", "stdev", "min", "max"))
        for (p, t), values in times.items():
            mean = statistics.mean(values)
            sd = statistics.stdev(values)
            w.writerow([p, t, len(values), "%.4f" % mean, "%.4f" % sd,
                        "%.4f" % min(values), "%.4f" % max(values)])
            print("%-10s %-13s %8.4f %8.4f %8.4f %8.4f" % (p, t, mean, sd, min(values), max(values)))

    print("written to", out)


if __name__ == "__main__":
    main()
