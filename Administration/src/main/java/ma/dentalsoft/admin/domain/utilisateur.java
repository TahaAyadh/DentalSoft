package ma.dentalsoft.admin.domain;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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