
package com.panamamatrix.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorMonteCarloPricerTest {

    @Test
    void vectorPriceShouldMatchScalarPrice() {

        OptionInputs inputs = new OptionInputs(
                100.0,
                100.0,
                0.05,
                0.20,
                1.0,
                100_000,
                42L
        );

        PricingResult scalarResult =
                new MonteCarloPricer().priceEuropeanCall(inputs);

        PricingResult vectorResult =
                new VectorMonteCarloPricer().priceEuropeanCall(inputs);

        assertEquals(
                scalarResult.estimatedPrice(),
                vectorResult.estimatedPrice(),
                1.0e-9,
                "Vector price should closely match scalar price."
        );
    }

    @Test
    void vectorPricerShouldHandleIncompleteFinalBatch() {

        // 10,003 paths deliberately creates an incomplete final vector batch.
        OptionInputs inputs = new OptionInputs(
                100.0,
                100.0,
                0.05,
                0.20,
                1.0,
                10_003,
                42L
        );

        PricingResult result =
                new VectorMonteCarloPricer().priceEuropeanCall(inputs);

        assertEquals(10_003, result.paths());
        assertTrue(Double.isFinite(result.estimatedPrice()));
        assertTrue(result.estimatedPrice() >= 0.0);
    }

    @Test
    void vectorPricerShouldHandleZeroMaturity() {

        OptionInputs inputs = new OptionInputs(
                110.0,
                100.0,
                0.05,
                0.20,
                0.0,
                1_000,
                42L
        );

        PricingResult result =
                new VectorMonteCarloPricer().priceEuropeanCall(inputs);

        assertEquals(10.0, result.estimatedPrice(), 1.0e-9);
        assertEquals(1_000, result.paths());
    }
}
