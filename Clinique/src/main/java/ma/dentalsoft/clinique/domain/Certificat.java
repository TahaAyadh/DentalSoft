package ma.dentalsoft.clinique.domain;
import java.time.LocalDate;

public class Certificat {
    private Long id;
    private Long consultationId;
    private String type;
    private String contenu;
    private LocalDate dateEmission;
    private Integer joursRepos;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }

    public Integer getJoursRepos() { return joursRepos; }
    public void setJoursRepos(Integer joursRepos) { this.joursRepos = joursRepos; }
}
