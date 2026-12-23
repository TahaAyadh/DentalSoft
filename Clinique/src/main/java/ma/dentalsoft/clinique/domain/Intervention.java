package ma.dentalsoft.clinique.domain;
import java.time.LocalDate;

public class Intervention {
    private Long id;
    private Long consultationId;
    private Long acteId;
    private LocalDate dateIntervention;
    private String dent;
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }

    public Long getActeId() { return acteId; }
    public void setActeId(Long acteId) { this.acteId = acteId; }

    public LocalDate getDateIntervention() { return dateIntervention; }
    public void setDateIntervention(LocalDate dateIntervention) { this.dateIntervention = dateIntervention; }

    public String getDent() { return dent; }
    public void setDent(String dent) { this.dent = dent; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
