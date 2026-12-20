# Week 1 Results Report

## Environment
- Date: 20 December 2026
- Computer / CPU: Windows computer (processor model not captured)
- Installed RAM: Approximately 8 GB
- Operating system: Windows 11 Home Single Language
- JDK vendor and version: Oracle JDK 25.0.1
- Maven version: Apache Maven 3.10.3

## Off-heap memory experiment

| Requested allocation | Result | Notes |
|---|---|---|
| 1 MiB | Successful | Allocated 1,048,576 bytes; first and last float values were read successfully. |
| 100 MiB | Not run | Not tested. |
| 2048 MiB (2 GiB) | Not run | Not tested. |

The 1 MiB demonstration completed successfully.
- First float: 123.50
- Last float: 987.25
- Arena closes and releases its associated native memory.

## Scalar Monte Carlo experiment

Two runs were performed for each path count.

| Paths | Run 1 price | Run 1 time (ms) | Run 2 price | Run 2 time (ms) |
|---:|---:|---:|---:|---:|
| 100,000 | 10.417716 | 8.599 | 10.417716 | 9.079 |
| 1,000,000 | 10.450045 | 46.847 | 10.450045 | 40.627 |

### Average performance

| Paths | Average elapsed time (ms) | Average throughput (paths/sec) |
|---:|---:|---:|
| 100,000 | 8.839 | 11,313,497 |
| 1,000,000 | 43.737 | 22,863,937 |

Average throughput is calculated using total simulated paths divided by total elapsed time across the two runs.

## Test results
- `mvn clean test`: BUILD SUCCESS
- Number of tests passed: 5
- Failures: 0
- Errors: 0
- Skipped: 0

## Observations
- The 1 MiB off-heap memory demonstration completed successfully.
- Both Monte Carlo experiments completed successfully.
- The estimated price was repeatable for each path count because a fixed random seed was used.
- The 1,000,000-path experiment took longer than the 100,000-path experiment.
- Throughput varied between runs.
- The 100 MiB and 2 GiB memory experiments were not performed.

## Week 1 conclusion

The Week 1 project foundation was successfully implemented and tested.

Off-heap memory allocation and read/write operations were demonstrated using the Java Foreign Function and Memory API. The scalar Monte Carlo pricing baseline successfully calculated European call option prices using geometric Brownian motion.

Both 100,000-path and 1,000,000-path experiments completed successfully. All five automated tests passed.

The Week 1 foundation is ready for the Week 2 Vector API implementation and performance comparison.