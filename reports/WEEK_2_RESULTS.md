
# Week 2 Results Report

## Project
PanamaMatrix - Off-Heap Quantitative Pricing Engine

## Objective
Implement Java Vector API-based Monte Carlo pricing and compare its performance against the existing scalar implementation.

## Environment
- Date: 20 December 2026
- Operating System: Windows 11 Home Single Language
- JDK: Oracle JDK 25.0.1
- Maven: Apache Maven 3.10.3
- Installed RAM: Approximately 8 GB
- Vector API: jdk.incubator.vector

## Implementation Completed

1. Configured the Java Vector API in Maven.
2. Added VectorMonteCarloPricer.java.
3. Retained MonteCarloPricer.java as the scalar baseline.
4. Used DoubleVector.SPECIES_PREFERRED for vector processing.
5. Implemented masked vector loading to handle incomplete final batches.
6. Added automated tests for vector pricing.
7. Updated Main.java to compare scalar and vector implementations.

## Testing Results

Command:
mvn clean test

- Total tests: 8
- Passed: 8
- Failed: 0
- Errors: 0
- Skipped: 0

BUILD SUCCESS

## Benchmark Results

Both implementations used identical option inputs and random seed.

Five benchmark rounds were performed after two warm-up runs.

### 100,000 Simulation Paths

| Metric | Scalar | Vector |
|---|---:|---:|
| Average execution time | 2.979 ms | 3.032 ms |
| Throughput | 33,569,889.15 | 32,985,229.21 paths/sec |
| Estimated price | 10.417715836 | 10.417715836 |

Speedup: 0.983x

Observation: Scalar was slightly faster in this measurement.

### 1,000,000 Simulation Paths

| Metric | Scalar | Vector |
|---|---:|---:|
| Average execution time | 29.454 ms | 26.335 ms |
| Throughput | 33,951,361.28 | 37,972,972.36 paths/sec |
| Estimated price | 10.450045090 | 10.450045090 |

Speedup: 1.118x

Observation: Vector was approximately 11.8% faster in this measurement.

## Technical Notes

- Random number generation remains scalar.
- Exponential calculations remain scalar.
- Vector API operations are used for payoff calculation and payoff summation.
- Masked vector loading handles incomplete final batches.
- Both implementations produced identical displayed estimated prices.

## Conclusion

The Java Vector API implementation was successfully integrated and tested.

The initial benchmark showed that vector processing was slightly slower at 100,000 paths but faster at 1,000,000 paths.

The results suggest that vector processing may provide benefits for larger workloads. More repeated and controlled benchmarks are required before drawing a definitive performance conclusion.

## Week 2 Status

- [x] Vector API configured
- [x] Vector pricing implementation completed
- [x] Scalar baseline retained
- [x] Vector tests completed
- [x] Benchmark comparison completed
- [x] Results documented
