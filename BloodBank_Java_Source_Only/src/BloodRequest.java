import java.io.Serializable;
import java.time.LocalDate;
import java.util.Locale;

public class BloodRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int requestId;
    private final String patientName;
    private final String bloodGroup;
    private final int units;
    private final String hospital;
    private final LocalDate requestDate;
    private String status;

    public BloodRequest(int requestId, String patientName, String bloodGroup, int units, String hospital) {
        this.requestId = requestId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup.toUpperCase(Locale.ROOT);
        this.units = units;
        this.hospital = hospital;
        this.requestDate = LocalDate.now();
        this.status = "PENDING";
    }

    public int getRequestId() { return requestId; }
    public String getPatientName() { return patientName; }
    public String getBloodGroup() { return bloodGroup; }
    public int getUnits() { return units; }
    public String getHospital() { return hospital; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Request #%d | Patient: %s | Group: %s | Units: %d | Hospital: %s | Date: %s | Status: %s",
                requestId, patientName, bloodGroup, units, hospital, requestDate, status);
    }
}
