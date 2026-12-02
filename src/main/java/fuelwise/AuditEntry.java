package fuelwise;

/** One entry in the admin audit trail. */
public class AuditEntry {
    private final String id;
    private final String timestamp;
    private final String action;
    private final String actor;
    private final String role;
    private final String details;

    public AuditEntry(String id, String timestamp, String action, String actor, String role,
                      String details) {
        this.id = id;
        this.timestamp = timestamp;
        this.action = action;
        this.actor = actor;
        this.role = role;
        this.details = details;
    }

    public String getId() {
        return id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getAction() {
        return action;
    }

    public String getActionLabel() {
        return action.replace('_', ' ');
    }

    public String getActor() {
        return actor;
    }

    public String getRole() {
        return role;
    }

    public String getDetails() {
        return details;
    }
}
