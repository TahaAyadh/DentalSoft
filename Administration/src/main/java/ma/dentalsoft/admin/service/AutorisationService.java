package ma.dentalsoft.admin.service;

public interface AutorisationService {
    boolean hasRole(String roleCode);
    boolean hasPermission(String permission);
    void requirePermission(String permission);
}
