package com.panamamatrix.pricing;

import java.util.SplittableRandom;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

public final class VectorMonteCarloPricer {

    private static final VectorSpecies<Float> SPECIES = FloatVector.SPECIES_256;
    private static final int LANE_COUNT = SPECIES.length(); // 8 floats per 256-bit register

    /**
     * SIMD-vectorized Monte Carlo estimator for a European call option.
     * Pre-generates standard normals in small reusable L1-cache-friendly batches
     * and evaluates payoffs 8 paths at a time using FloatVector.SPECIES_256.
     */
    public PricingResult priceEuropeanCall(OptionInputs inputs) {
        long start = System.nanoTime();

        if (inputs.timeToMaturityYears() == 0.0) {
            double payoff = Math.max(inputs.spotPrice() - inputs.strikePrice(), 0.0);
            return new PricingResult(payoff, inputs.paths(), System.nanoTime() - start);
        }

        SplittableRandom random = new SplittableRandom(inputs.randomSeed());

        float spot = (float) inputs.spotPrice();
        float strike = (float) inputs.strikePrice();
        float drift = (float) ((inputs.riskFreeRate() - 0.5 * inputs.volatility() * inputs.volatility())
                * inputs.timeToMaturityYears());
        float diffusion = (float) (inputs.volatility() * Math.sqrt(inputs.timeToMaturityYears()));
        double discount = Math.exp(-inputs.riskFreeRate() * inputs.timeToMaturityYears());

        FloatVector vSpot = FloatVector.broadcast(SPECIES, spot);
        FloatVector vStrike = FloatVector.broadcast(SPECIES, strike);
        FloatVector vDrift = FloatVector.broadcast(SPECIES, drift);
        FloatVector vDiffusion = FloatVector.broadcast(SPECIES, diffusion);
        FloatVector vZero = FloatVector.zero(SPECIES);

        float[] zBuffer = new float[LANE_COUNT];
        double payoffSum = 0.0;

        long totalPaths = inputs.paths();
        long vectorizedLimit = totalPaths - (totalPaths % LANE_COUNT);

        for (long i = 0; i < vectorizedLimit; i += LANE_COUNT) {
            for (int lane = 0; lane < LANE_COUNT; lane++) {
                zBuffer[lane] = nextStandardNormal(random);
            }

            FloatVector vZ = FloatVector.fromArray(SPECIES, zBuffer, 0);
            FloatVector vExponent = vDrift.add(vDiffusion.mul(vZ));
            FloatVector vTerminal = vSpot.mul(vExponent.lanewise(VectorOperators.EXP));
            FloatVector vPayoff = vTerminal.sub(vStrike).max(vZero);

            payoffSum += vPayoff.reduceLanes(VectorOperators.ADD);
        }

        // Handle remaining tail paths (fewer than 8)
        for (long i = vectorizedLimit; i < totalPaths; i++) {
            float z = nextStandardNormal(random);
            double terminal = inputs.spotPrice() * Math.exp(drift + diffusion * z);
            payoffSum += Math.max(terminal - inputs.strikePrice(), 0.0);
        }

        double estimate = discount * (payoffSum / totalPaths);
        long elapsed = System.nanoTime() - start;

        return new PricingResult(estimate, totalPaths, elapsed);
    }

    private float nextStandardNormal(SplittableRandom random) {
        double u1 = Math.max(random.nextDouble(), 1.0e-12);
        double u2 = random.nextDouble();
        return (float) (Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2));
    }
}
