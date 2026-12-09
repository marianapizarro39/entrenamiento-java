package co.ceiba.gestionpersonas.repository;

import co.ceiba.gestionpersonas.domain.Persona;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Locale;

public class PersonaSpecifications {

    private PersonaSpecifications() {
    }

    public static Specification<Persona> nombreContiene(String nombre) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("nombre")), "%" + nombre.toLowerCase(Locale.ROOT) + "%");
    }

    public static Specification<Persona> apellidoContiene(String apellido) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("apellido")), "%" + apellido.toLowerCase(Locale.ROOT) + "%");
    }

    public static Specification<Persona> edadMinima(int edad, LocalDate hoy) {
        LocalDate limite = hoy.minusYears(edad);
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("fechaNacimiento"), limite);
    }

    public static Specification<Persona> edadMaxima(int edad, LocalDate hoy) {
        LocalDate limite = hoy.minusYears(edad + 1L);
        return (root, query, cb) -> cb.greaterThan(root.get("fechaNacimiento"), limite);
    }
}
