
package ma.dentalsoft.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UtilisateurDTO {

    private Long id;
    private String login;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String adresse;
    private String specialite;
    private Boolean actif;
    private LocalDateTime createdAt;
}
