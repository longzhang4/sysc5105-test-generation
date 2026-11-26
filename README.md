# SYSC 5105 Project: Automated Test Case Generation

<!-- AI-assisted: the Requirements, Tool versions and Running sections below were written with Claude Code -->
## Requirements

- JDK 11 (tested with Eclipse Temurin 11.0.32)
- Maven is not needed, the wrapper `./mvnw` downloads Maven 3.10.2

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
<!-- end of AI-assisted sections -->
