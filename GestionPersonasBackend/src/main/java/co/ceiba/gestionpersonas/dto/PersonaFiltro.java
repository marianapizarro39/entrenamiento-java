package co.ceiba.gestionpersonas.dto;

public record PersonaFiltro(
        String nombre,
        String apellido,
        Integer edadMinima,
        Integer edadMaxima
) {
}
