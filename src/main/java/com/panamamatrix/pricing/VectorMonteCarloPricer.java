
package com.panamamatrix.pricing;

import java.util.SplittableRandom;

import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorMask;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

public final class VectorMonteCarloPricer {

    // Select the preferred vector size supported by the CPU and JVM.
    private static final VectorSpecies<Double> SPECIES =
            DoubleVector.SPECIES_PREFERRED;

    /**
     * Vectorized Monte Carlo estimator for a European call option.
     * Random number generation and exponential calculations remain scalar.
     * Payoff calculation and payoff summation use the Vector API.
     */
    public PricingResult priceEuropeanCall(OptionInputs inputs) {

        long start = System.nanoTime();

        if (inputs.timeToMaturityYears() == 0.0) {
            double payoff = Math.max(
                    inputs.spotPrice() - inputs.strikePrice(), 0.0
            );

            return new PricingResult(
                    payoff,
                    inputs.paths(),
                    System.nanoTime() - start
            );
        }

        SplittableRandom random =
                new SplittableRandom(inputs.randomSeed());

        double drift = (inputs.riskFreeRate()
                - 0.5 * inputs.volatility() * inputs.volatility())
                * inputs.timeToMaturityYears();

        double diffusion = inputs.volatility()
                * Math.sqrt(inputs.timeToMaturityYears());

        double discount = Math.exp(
                -inputs.riskFreeRate()
                        * inputs.timeToMaturityYears()
        );

        int lanes = SPECIES.length();

        double[] terminalPrices = new double[lanes];

        double payoffSum = 0.0;

        for (long base = 0; base < inputs.paths(); base += lanes) {

            int activeLanes = (int) Math.min(
                    lanes,
                    inputs.paths() - base
            );

            // Generate stock prices for this batch.
            for (int i = 0; i < activeLanes; i++) {

                double z = nextStandardNormal(random);

                terminalPrices[i] = inputs.spotPrice()
                        * Math.exp(drift + diffusion * z);
            }

            // Mask ensures that the final incomplete batch is handled safely.
            VectorMask<Double> mask =
                    SPECIES.indexInRange(0, activeLanes);

            // Load stock prices into a vector.
            DoubleVector stockPrices =
                    DoubleVector.fromArray(
                            SPECIES,
                            terminalPrices,
                            0,
                            mask
                    );

            // Calculate option payoffs using vector operations.
            DoubleVector payoffs = stockPrices
                    .sub(inputs.strikePrice())
                    .max(DoubleVector.zero(SPECIES));

            // Add the batch payoff values to the total.
            payoffSum += payoffs.reduceLanes(VectorOperators.ADD);
        }

        double estimate = discount
                * (payoffSum / inputs.paths());

        long elapsed = System.nanoTime() - start;

        return new PricingResult(
                estimate,
                inputs.paths(),
                elapsed
        );
    }

    // Box-Muller transform for standard normal random values.
    private double nextStandardNormal(SplittableRandom random) {

        double u1 = Math.max(random.nextDouble(), 1.0e-12);
        double u2 = random.nextDouble();

        return Math.sqrt(-2.0 * Math.log(u1))
                * Math.cos(2.0 * Math.PI * u2);
    }
}
