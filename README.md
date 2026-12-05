# SYSC 5105 Project: Automated Test Case Generation

## Requirements

- JDK 11 (tested with Eclipse Temurin 11.0.32)
- Maven is not needed, the wrapper `./mvnw` downloads Maven 3.10.2
- PICT, only to regenerate the combinatorial test tables (macOS: `brew install pict`)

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

