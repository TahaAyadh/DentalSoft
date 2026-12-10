package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.utilisateur;

public class SessionImplem implements SessionService {

    private Long currentUserId = null;

    @Override
    public synchronized void openSession(utilisateur user) {

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "Utilisateur invalide"
            );
        }

        if (!Boolean.TRUE.equals(user.getActif())) {
            throw new SecurityException(
                    "Compte inactif"
            );
        }

        if (isAuthenticated()) {
            throw new IllegalStateException(
                    "Une session est déjà active"
            );
        }

        currentUserId = user.getId();
    }

    @Override
    public synchronized void closeSession() {
        currentUserId = null;
    }

    @Override
    public synchronized boolean isAuthenticated() {
        return currentUserId != null;
    }

    @Override
    public synchronized Long getCurrentUserId() {

        if (!isAuthenticated()) {
            throw new SecurityException(
                    "Aucune session active"
            );
        }

        return currentUserId;
    }
}
