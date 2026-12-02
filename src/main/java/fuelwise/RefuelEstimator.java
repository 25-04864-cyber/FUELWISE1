package fuelwise;

/**
 * Smart Refuel Cost Estimator, ported from RefuelEstimator.ts.
 * Extra travel = round trip to the farther station minus the round trip to the
 * nearest one; the extra fuel is priced at the nearest station's rate.
 */
public class RefuelEstimator {
    private final double liters;
    private final double efficiencyKmPerL;
    private final double nearPrice;
    private final double nearDistanceKm;
    private final double farPrice;
    private final double farDistanceKm;

    public RefuelEstimator(double liters, double efficiencyKmPerL, double nearPrice,
                           double nearDistanceKm, double farPrice, double farDistanceKm) {
        this.liters = clean(liters);
        this.efficiencyKmPerL = clean(efficiencyKmPerL);
        this.nearPrice = clean(nearPrice);
        this.nearDistanceKm = clean(nearDistanceKm);
        this.farPrice = clean(farPrice);
        this.farDistanceKm = clean(farDistanceKm);
    }

    private static double clean(double value) {
        return Double.isFinite(value) && value > 0 ? value : 0;
    }

    public Result calculate() {
        boolean valid = liters > 0 && efficiencyKmPerL > 0 && nearPrice > 0 && farPrice > 0;

        double grossSavings = liters * (nearPrice - farPrice);
        double extraDistanceKm = Math.max(0, 2 * (farDistanceKm - nearDistanceKm));
        double extraFuelLiters = efficiencyKmPerL > 0 ? extraDistanceKm / efficiencyKmPerL : 0;
        double extraTravelCost = extraFuelLiters * nearPrice;
        double netSavings = grossSavings - extraTravelCost;
        double perLiterSaving = nearPrice - farPrice;
        Double breakEvenLiters = perLiterSaving > 0 ? extraTravelCost / perLiterSaving : null;

        return new Result(valid, FuelMath.round2(grossSavings), FuelMath.round1(extraDistanceKm),
                FuelMath.round2(extraFuelLiters), FuelMath.round2(extraTravelCost),
                FuelMath.round2(netSavings), breakEvenLiters);
    }

    /** Immutable result of one estimation. */
    public static class Result {
        private final boolean valid;
        private final double grossSavings;
        private final double extraDistanceKm;
        private final double extraFuelLiters;
        private final double extraTravelCost;
        private final double netSavings;
        private final Double breakEvenLiters;

        public Result(boolean valid, double grossSavings, double extraDistanceKm,
                      double extraFuelLiters, double extraTravelCost, double netSavings,
                      Double breakEvenLiters) {
            this.valid = valid;
            this.grossSavings = grossSavings;
            this.extraDistanceKm = extraDistanceKm;
            this.extraFuelLiters = extraFuelLiters;
            this.extraTravelCost = extraTravelCost;
            this.netSavings = netSavings;
            this.breakEvenLiters = breakEvenLiters;
        }

        public boolean isValid() {
            return valid;
        }

        public boolean isWorthIt() {
            return valid && netSavings > 0;
        }

        public double getGrossSavings() {
            return grossSavings;
        }

        public double getExtraDistanceKm() {
            return extraDistanceKm;
        }

        public double getExtraFuelLiters() {
            return extraFuelLiters;
        }

        public double getExtraTravelCost() {
            return extraTravelCost;
        }

        public double getNetSavings() {
            return netSavings;
        }

        public Double getBreakEvenLiters() {
            return breakEvenLiters;
        }
    }
}
