
package ma.dentalsoft.admin.controller;

import ma.dentalsoft.admin.domain.utilisateur;
import ma.dentalsoft.admin.dto.UtilisateurDTO;
import ma.dentalsoft.admin.dto.UtilisateurMapper;
import ma.dentalsoft.admin.service.UtilisateurService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = Objects.requireNonNull(utilisateurService);
    }

    public UtilisateurDTO creerUtilisateur(
            UtilisateurDTO dto,
            String password
    ) {
        Objects.requireNonNull(dto, "Utilisateur obligatoire");

        utilisateur user = UtilisateurMapper.toEntity(dto);

        utilisateur nouveau =
                utilisateurService.creerUtilisateur(user, password);

        return UtilisateurMapper.toDTO(nouveau);
    }

    public Optional<UtilisateurDTO> trouverParId(Long id) {
        return utilisateurService.trouverParId(id)
                .map(UtilisateurMapper::toDTO);
    }

    public List<UtilisateurDTO> listerUtilisateurs() {
        return utilisateurService.listerUtilisateurs()
                .stream()
                .map(UtilisateurMapper::toDTO)
                .toList();
    }

    public void modifierUtilisateur(UtilisateurDTO dto) {
        Objects.requireNonNull(dto, "Utilisateur obligatoire");

        utilisateur user = UtilisateurMapper.toEntity(dto);

        utilisateurService.modifierUtilisateur(user);
    }

    public void changerMotDePasse(
            Long id,
            String nouveauMotDePasse
    ) {
        utilisateurService.changerMotDePasse(
                id,
                nouveauMotDePasse
        );
    }

    public void activerUtilisateur(Long id) {
        utilisateurService.activerUtilisateur(id);
    }

    public void desactiverUtilisateur(Long id) {
        utilisateurService.desactiverUtilisateur(id);
    }
}
