package fuelwise;

import java.util.ArrayList;

/**
 * A crowdsourced price report. Its status changes only through validation or
 * an admin review, mirroring PriceSubmission in PriceValidator.ts.
 */
public class PriceReport {
    public static final String VERIFIED = "verified";
    public static final String FLAGGED = "flagged";
    public static final String APPROVED = "approved";
    public static final String REJECTED = "rejected";

    private final String id;
    private final String stationId;
    private final String stationName;
    private final String fuelTypeKey;
    private final double submittedPrice;
    private final double previousPrice;
    private final boolean hasPreviousPrice;
    private final double deviationPct;
    private final String submittedBy;
    private final String role;
    private final String source;
    private final String note;
    private final String createdAt;

    private String status;
    private ArrayList<String> reasons;
    private String reviewedBy;
    private String reviewedAt;

    public PriceReport(String id, String stationId, String stationName, String fuelTypeKey,
                       double submittedPrice, double previousPrice, boolean hasPreviousPrice,
                       String submittedBy, String role, String source, String note, String createdAt) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Report id is required.");
        }
        if (stationId == null || stationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Station is required for a report.");
        }
        if (!FuelTypes.isValid(fuelTypeKey)) {
            throw new IllegalArgumentException("Unknown fuel type for the report.");
        }
        if (Double.isNaN(submittedPrice) || Double.isInfinite(submittedPrice)) {
            throw new IllegalArgumentException("Price must be a number.");
        }
        this.id = id;
        this.stationId = stationId;
        this.stationName = stationName;
        this.fuelTypeKey = fuelTypeKey;
        this.submittedPrice = submittedPrice;
        this.previousPrice = previousPrice;
        this.hasPreviousPrice = hasPreviousPrice;
        this.deviationPct = hasPreviousPrice && previousPrice > 0
                ? ((submittedPrice - previousPrice) / previousPrice) * 100
                : 0;
        this.submittedBy = submittedBy;
        this.role = role;
        this.source = source;
        this.note = note == null ? "" : note;
        this.createdAt = createdAt;
        this.status = FLAGGED;
        this.reasons = new ArrayList<>();
        this.reviewedBy = null;
        this.reviewedAt = null;
    }

    public void applyOutcome(String newStatus, ArrayList<String> newReasons) {
        this.status = newStatus;
        this.reasons = newReasons == null ? new ArrayList<>() : new ArrayList<>(newReasons);
    }

    public void approve(String adminName) {
        review(APPROVED, adminName);
    }

    public void reject(String adminName) {
        review(REJECTED, adminName);
    }

    private void review(String nextStatus, String adminName) {
        if (!FLAGGED.equals(status)) {
            throw new IllegalStateException("Only flagged reports can be reviewed.");
        }
        this.status = nextStatus;
        this.reviewedBy = adminName;
        this.reviewedAt = FuelMath.nowStamp();
    }

    public String getReasonsText() {
        return String.join(" ", reasons);
    }

    public ArrayList<String> getReasons() {
        return new ArrayList<>(reasons);
    }

    public String getId() {
        return id;
    }

    public String getStationId() {
        return stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public String getFuelTypeKey() {
        return fuelTypeKey;
    }

    public double getSubmittedPrice() {
        return submittedPrice;
    }

    public double getPreviousPrice() {
        return previousPrice;
    }

    public boolean hasPreviousPrice() {
        return hasPreviousPrice;
    }

    public double getDeviationPct() {
        return deviationPct;
    }

    public String getSubmittedBy() {
        return submittedBy;
    }

    public String getRole() {
        return role;
    }

    public String getSource() {
        return source;
    }

    public String getNote() {
        return note;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getStatus() {
        return status;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }
}
