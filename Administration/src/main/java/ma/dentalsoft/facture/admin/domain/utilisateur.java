package ma.dentalsoft.facture.admin.domain;
import java.time.LocalDateTime;
public class utilisateur {
    private Long id;
    private String login;
    private String passwordHash;

    private String nom;
    private String prenom;

    private String email;
    private String telephone;
    private String adresse;
    private String specialite;

    private Boolean actif;
    private LocalDateTime createdAt;
}
