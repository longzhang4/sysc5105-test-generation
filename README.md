<!-- AI-assisted: written with Claude Code -->
# SYSC 5105 Project: Automated Test Case Generation

Category-partition, combinatorial and metamorphic testing applied to two programs:

- a quadratic equation solver (ax^2 + bx + c = 0)
- a date converter (YYYY-MM-DD to DD/MM/YYYY)

Each technique is measured by number of tests, branch coverage (JaCoCo),
mutation score (PIT) and execution time.

## Requirements

- JDK 11 (tested with Eclipse Temurin 11.0.32)
- Maven is not needed, the wrapper `./mvnw` downloads Maven 3.10.2

## Folders

| Folder | Contents |
|---|---|
| `src/main/java` | programs under test |
| `src/test/java` | JUnit 5 tests, one package per technique |
| `specs/` | category-partition specs, combinatorial models, metamorphic relations |
| `scripts/` | scripts that run the experiment and collect numbers |
| `results/` | raw results: coverage, mutation and timing data |
| `report/` | the IEEE report |

Each folder has its own README.md.

## Tool versions

| Tool | Version |
|---|---|
| JUnit Jupiter | 5.14.4 |
| JaCoCo | 0.8.16 |
| PIT (pitest-maven) | 1.30.2 |
| pitest-junit5-plugin | 1.2.3 |
| Maven | 3.10.2 |

## Running

```
./mvnw clean test                                      # tests + JaCoCo report in target/site/jacoco
./mvnw org.pitest:pitest-maven:mutationCoverage        # PIT report in target/pit-reports
```

## AI use

Files written with help from an AI tool carry an "AI-assisted" comment at the top.
The full AI use statement is in the report.
