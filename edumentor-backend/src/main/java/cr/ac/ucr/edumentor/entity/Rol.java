package cr.ac.ucr.edumentor.entity;

// Paso 1: Roles del sistema. Spring Security los prefija con "ROLE_" en Usuario.getAuthorities()
// para evaluarlos en reglas como @PreAuthorize("hasRole('COORDINADOR')").
public enum Rol {
    ESTUDIANTE,
    TUTOR,
    COORDINADOR
}
