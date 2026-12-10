package co.ceiba.gestionpersonas.service.impl;

import co.ceiba.gestionpersonas.domain.Persona;
import co.ceiba.gestionpersonas.dto.PaginaResponse;
import co.ceiba.gestionpersonas.dto.PersonaFiltro;
import co.ceiba.gestionpersonas.dto.PersonaRequest;
import co.ceiba.gestionpersonas.dto.PersonaResponse;
import co.ceiba.gestionpersonas.exception.EmailYaExisteException;
import co.ceiba.gestionpersonas.exception.FiltroInvalidoException;
import co.ceiba.gestionpersonas.exception.PersonaNoEncontradaException;
import co.ceiba.gestionpersonas.repository.PersonaRepository;
import co.ceiba.gestionpersonas.repository.PersonaSpecifications;
import co.ceiba.gestionpersonas.service.PersonaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;

@Service
public class PersonaServiceImpl implements PersonaService {

    private static final Logger log = LoggerFactory.getLogger(PersonaServiceImpl.class);

    private static final int TAMANO_MAXIMO = 100;

    private static final Set<String> CAMPOS_ORDENABLES =
            Set.of("id", "nombre", "apellido", "email", "fechaNacimiento");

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
    @Transactional(readOnly = true)
    public PaginaResponse<PersonaResponse> listar(PersonaFiltro filtro, Pageable pageable) {
        validarFiltro(filtro);
        validarOrden(pageable.getSort());

        int tamano = Math.min(pageable.getPageSize(), TAMANO_MAXIMO);
        Sort ordenConDesempate = pageable.getSort().getOrderFor("id")!= null
                ? pageable.getSort()
                : pageable.getSort().and(Sort.by("id"));
        Pageable pageableSeguro = PageRequest.of(pageable.getPageNumber(), tamano, ordenConDesempate);

        log.info("Listando personas, página {} con tamaño {}",
                pageableSeguro.getPageNumber(), pageableSeguro.getPageSize());

        Page<PersonaResponse> pagina = personaRepository
                .findAll(construirSpecification(filtro), pageableSeguro)
                .map(this::aRespuesta);

        return PaginaResponse.desde(pagina);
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

    private void validarFiltro(PersonaFiltro filtro) {
        Integer minima = filtro.edadMinima();
        Integer maxima = filtro.edadMaxima();

        if ((minima != null && minima < 0) || (maxima != null && maxima < 0)) {
            throw new FiltroInvalidoException("La edad no puede ser negativa");
        }
        if (minima != null && maxima != null && minima > maxima) {
            throw new FiltroInvalidoException("La edad mínima no puede ser mayor que la edad máxima");
        }
    }

    private void validarOrden(Sort sort) {
        sort.forEach(orden -> {
            if (!CAMPOS_ORDENABLES.contains(orden.getProperty())) {
                throw new FiltroInvalidoException("El campo para ordenar no es válido: " + orden.getProperty());
            }
        });
    }

    private Specification<Persona> construirSpecification(PersonaFiltro filtro) {
        LocalDate hoy = LocalDate.now();
        // arranco con una condición que siempre se cumple y voy sumando los filtros que lleguen
        Specification<Persona> spec = (root, query, cb) -> cb.conjunction();

        if (filtro.nombre() != null && !filtro.nombre().isBlank()) {
            spec = spec.and(PersonaSpecifications.nombreContiene(filtro.nombre().trim()));
        }
        if (filtro.apellido() != null && !filtro.apellido().isBlank()) {
            spec = spec.and(PersonaSpecifications.apellidoContiene(filtro.apellido().trim()));
        }
        if (filtro.edadMinima() != null) {
            spec = spec.and(PersonaSpecifications.edadMinima(filtro.edadMinima(), hoy));
        }
        if (filtro.edadMaxima() != null) {
            spec = spec.and(PersonaSpecifications.edadMaxima(filtro.edadMaxima(), hoy));
        }
        return spec;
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
