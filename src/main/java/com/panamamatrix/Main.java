
package com.panamamatrix;

import com.panamamatrix.memory.OffHeapMemoryDemo;
import com.panamamatrix.pricing.MonteCarloPricer;
import com.panamamatrix.pricing.VectorMonteCarloPricer;
import com.panamamatrix.pricing.OptionInputs;
import com.panamamatrix.pricing.PricingResult;

public class Main {

    public static void main(String[] args) {

        long memorySizeMb = 1;
        long paths = 100_000;

        for (String arg : args) {
            if (arg.startsWith("--size-mb=")) {
                memorySizeMb = Long.parseLong(
                        arg.substring("--size-mb=".length()));
            } else if (arg.startsWith("--paths=")) {
                paths = Long.parseLong(
                        arg.substring("--paths=".length()));
            } else {
                throw new IllegalArgumentException(
                        "Unknown argument: " + arg);
            }
        }

        if (memorySizeMb <= 0 || paths <= 0) {
            throw new IllegalArgumentException(
                    "Memory size and paths must be greater than zero.");
        }

        System.out.println("==========================================");
        System.out.println("              PANAMAMATRIX");
        System.out.println("       Week 2 - Vector API Comparison");
        System.out.println("==========================================");

        System.out.println("\n[1] OFF-HEAP MEMORY DEMONSTRATION");
        OffHeapMemoryDemo.run(memorySizeMb);

        OptionInputs inputs = new OptionInputs(
                100.0, 100.0, 0.05, 0.20, 1.0, paths, 42L
        );

        MonteCarloPricer scalar = new MonteCarloPricer();
        VectorMonteCarloPricer vector = new VectorMonteCarloPricer();

        // Warm up both implementations before measuring.
        System.out.println("\nWarming up both implementations...");

        for (int i = 0; i < 2; i++) {
            scalar.priceEuropeanCall(inputs);
            vector.priceEuropeanCall(inputs);
        }

        // Perform five measurement rounds.
        int rounds = 5;

        long scalarTotalNanos = 0;
        long vectorTotalNanos = 0;

        PricingResult scalarResult = null;
        PricingResult vectorResult = null;

        System.out.println("Running " + rounds + " benchmark rounds...");

        for (int i = 0; i < rounds; i++) {

            scalarResult = scalar.priceEuropeanCall(inputs);
            scalarTotalNanos += scalarResult.elapsedNanos();

            vectorResult = vector.priceEuropeanCall(inputs);
            vectorTotalNanos += vectorResult.elapsedNanos();
        }

        double scalarAverageNanos =
                scalarTotalNanos / (double) rounds;

        double vectorAverageNanos =
                vectorTotalNanos / (double) rounds;

        double scalarAverageMs =
                scalarAverageNanos / 1_000_000.0;

        double vectorAverageMs =
                vectorAverageNanos / 1_000_000.0;

        double scalarThroughput =
                paths * 1_000_000_000.0 / scalarAverageNanos;

        double vectorThroughput =
                paths * 1_000_000_000.0 / vectorAverageNanos;

        double speedup =
                scalarAverageNanos / vectorAverageNanos;

        System.out.println("\n[2] SCALAR VS VECTOR COMPARISON");
        System.out.printf("Simulation paths       : %,d%n", paths);
        System.out.printf("Benchmark rounds       : %d%n", rounds);

        System.out.println("\n--- SCALAR IMPLEMENTATION ---");
        System.out.printf("Estimated price        : %.9f%n",
                scalarResult.estimatedPrice());
        System.out.printf("Average elapsed time   : %.3f ms%n",
                scalarAverageMs);
        System.out.printf("Average throughput     : %.2f paths/second%n",
                scalarThroughput);

        System.out.println("\n--- VECTOR IMPLEMENTATION ---");
        System.out.printf("Estimated price        : %.9f%n",
                vectorResult.estimatedPrice());
        System.out.printf("Average elapsed time   : %.3f ms%n",
                vectorAverageMs);
        System.out.printf("Average throughput     : %.2f paths/second%n",
                vectorThroughput);

        System.out.println("\n--- PERFORMANCE SUMMARY ---");
        System.out.printf("Price difference       : %.12f%n",
                Math.abs(scalarResult.estimatedPrice()
                        - vectorResult.estimatedPrice()));
        System.out.printf("Scalar / Vector speedup: %.3fx%n", speedup);

        if (speedup > 1.0) {
            System.out.println("Result: Vector implementation was faster.");
        } else if (speedup < 1.0) {
            System.out.println("Result: Scalar implementation was faster.");
        } else {
            System.out.println("Result: Both had approximately equal speed.");
        }

        System.out.println("\nWeek 2 comparison completed.");
    }
}
