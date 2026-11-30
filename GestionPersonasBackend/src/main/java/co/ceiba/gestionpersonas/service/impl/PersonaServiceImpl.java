package co.ceiba.gestionpersonas.service.impl;

import co.ceiba.gestionpersonas.domain.Persona;
import co.ceiba.gestionpersonas.dto.PersonaRequest;
import co.ceiba.gestionpersonas.dto.PersonaResponse;
import co.ceiba.gestionpersonas.exception.EmailYaExisteException;
import co.ceiba.gestionpersonas.exception.PersonaNoEncontradaException;
import co.ceiba.gestionpersonas.repository.PersonaRepository;
import co.ceiba.gestionpersonas.service.PersonaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class PersonaServiceImpl implements PersonaService {

    private static final Logger log = LoggerFactory.getLogger(PersonaServiceImpl.class);

    private final PersonaRepository personaRepository;

    public PersonaServiceImpl(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    @Override
    public PersonaResponse crear(PersonaRequest request) {
        String email = normalizarEmail(request.email());

        if (personaRepository.existsByEmail(email)) {
            throw new EmailYaExisteException(email);
        }

        Persona persona = new Persona(
                null,
                limpiarTexto(request.nombre()),
                limpiarTexto(request.apellido()),
                email,
                request.fechaNacimiento()
        );

        Persona guardada = personaRepository.save(persona);

        return aRespuesta(guardada);
    }

    @Override
    public List<PersonaResponse> listar() {
        return personaRepository.findAllByOrderByApellidoAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    private PersonaResponse aRespuesta(Persona persona) {
        return new PersonaResponse(
                persona.getId(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getEmail(),
                persona.getFechaNacimiento()
        );
    }

    @Override
    public PersonaResponse buscarPorId(Long id) {
        return personaRepository.findById(id)
                .map(this::aRespuesta)
                .orElseThrow(() -> new PersonaNoEncontradaException(id));
    }

    @Override
    @Transactional
    public PersonaResponse actualizar(Long id, PersonaRequest request) {
        log.info("Actualizando la persona con id {}", id);

        Persona persona = buscarPersonaOLanzarError(id);

        String email = normalizarEmail(request.email());

        if (emailLoTieneOtraPersona(email, id)) {
            log.warn("No se actualizó la persona con id {}: el email ya lo tiene otra persona", id);
            throw new EmailYaExisteException(email);
        }

        persona.setNombre(limpiarTexto(request.nombre()));
        persona.setApellido(limpiarTexto(request.apellido()));
        persona.setEmail(email);
        persona.setFechaNacimiento(request.fechaNacimiento());

        // Como el método es @Transactional, Hibernate guardaría estos cambios solo
        // al cerrar la transacción (dirty checking). Llamo a save() para que quede explícito.
        Persona actualizada = personaRepository.save(persona);

        return aRespuesta(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando la persona con id {}", id);

        Persona persona = buscarPersonaOLanzarError(id);

        personaRepository.delete(persona);

        log.info("Persona eliminada con id {}", id);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Persona buscarPersonaOLanzarError(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("No se encontró la persona con id {}", id);
                    return new PersonaNoEncontradaException(id);
                });
    }

    private boolean emailLoTieneOtraPersona(String email, Long id) {
        return personaRepository.existsByEmailAndIdNot(email, id);
    }

    private String limpiarTexto(String texto) {
        return texto.trim();
    }
}
