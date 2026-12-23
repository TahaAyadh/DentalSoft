
package ma.dentalsoft.admin.dto;

import ma.dentalsoft.admin.domain.utilisateur;

public final class UtilisateurMapper {

    private UtilisateurMapper() {
    }

    public static UtilisateurDTO toDTO(utilisateur user) {

        if (user == null) {
            throw new IllegalArgumentException("Utilisateur obligatoire");
        }

        UtilisateurDTO dto = new UtilisateurDTO();

        dto.setId(user.getId());
        dto.setLogin(user.getLogin());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setEmail(user.getEmail());
        dto.setTelephone(user.getTelephone());
        dto.setAdresse(user.getAdresse());
        dto.setSpecialite(user.getSpecialite());
        dto.setActif(user.getActif());
        dto.setCreatedAt(user.getCreatedAt());

        return dto;
    }

    public static utilisateur toEntity(UtilisateurDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException("DTO obligatoire");
        }

        utilisateur user = new utilisateur();

        user.setId(dto.getId());
        user.setLogin(dto.getLogin());
        user.setNom(dto.getNom());
        user.setPrenom(dto.getPrenom());
        user.setEmail(dto.getEmail());
        user.setTelephone(dto.getTelephone());
        user.setAdresse(dto.getAdresse());
        user.setSpecialite(dto.getSpecialite());
        user.setActif(dto.getActif());
        user.setCreatedAt(dto.getCreatedAt());

        return user;
    }
}
