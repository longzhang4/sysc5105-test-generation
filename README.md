# SYSC 5105 Project: Automated Test Case Generation

## Requirements

- JDK 11 (tested with Eclipse Temurin 11.0.32)
- Maven is not needed, the wrapper `./mvnw` downloads Maven 3.10.2
- PICT, to regenerate the combinatorial test tables and to run `scripts/timing.py` (macOS: `brew install pict`)
- Python 3, to run the two scripts in `scripts/`

## Tool versions

| Tool | Version |
|---|---|
| JUnit Jupiter | 5.14.4 |
| JaCoCo | 0.8.16 |
| PIT (pitest-maven) | 1.30.2 |
| pitest-junit5-plugin | 1.2.3 |
| Maven | 3.10.2 |
| PICT | 3.7.4 |

## Running

```
./mvnw clean test                                      # tests + JaCoCo report in target/site/jacoco
./mvnw org.pitest:pitest-maven:mutationCoverage        # PIT report in target/pit-reports
```

The combinatorial test tables are already in the repo. To make them again (run from the project root):

```
pict src/test/resources/quadratic/ct-model.txt /o:2 > src/test/resources/quadratic/ct-2way.tsv
pict src/test/resources/quadratic/ct-model.txt /o:3 > src/test/resources/quadratic/ct-3way.tsv
pict src/test/resources/date/ct-model.txt /o:2 > src/test/resources/date/ct-2way.tsv
pict src/test/resources/date/ct-model.txt /o:3 > src/test/resources/date/ct-3way.tsv
```

PICT gives the same tables every time for the same model, so `git diff` should show no change.


To measure the execution time of each test suite, of all suites of a program together and of PICT (Python 3, JDK 11, PICT must be installed), give the number of runs and an output folder:

```
python3 scripts/timing.py 10 OUTPUT_FOLDER
```

It writes `timing-raw.csv` (every run) and `timing-summary.csv` (mean, standard deviation, min, max). Test times are read from the surefire reports, so Maven start-up is not counted.

To measure branch coverage (JaCoCo) and mutation score (PIT, DEFAULTS and ALL mutators) of each test suite and of all suites of a program together, give an output folder:

```
python3 scripts/scores.py OUTPUT_FOLDER
```

It writes `scores-summary.csv` (one line per suite) and keeps the JaCoCo and PIT csv files of each suite in `jacoco/` and `pit/`. It takes about 3 minutes.

## Results

The raw data used in the report is in `results/`. See `results/read.me` for what is in `before/` and `after/`, how the numbers were measured and how to regenerate them.
