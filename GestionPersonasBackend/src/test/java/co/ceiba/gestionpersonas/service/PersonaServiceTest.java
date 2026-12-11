package co.ceiba.gestionpersonas.service;

import co.ceiba.gestionpersonas.domain.Persona;
import co.ceiba.gestionpersonas.dto.PaginaResponse;
import co.ceiba.gestionpersonas.dto.PersonaFiltro;
import co.ceiba.gestionpersonas.dto.PersonaRequest;
import co.ceiba.gestionpersonas.dto.PersonaResponse;
import co.ceiba.gestionpersonas.exception.EmailYaExisteException;
import co.ceiba.gestionpersonas.exception.FiltroInvalidoException;
import co.ceiba.gestionpersonas.exception.PersonaNoEncontradaException;
import co.ceiba.gestionpersonas.repository.PersonaRepository;
import co.ceiba.gestionpersonas.service.impl.PersonaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonaServiceTest {

    @Mock
    private PersonaRepository personaRepository;

    @InjectMocks
    private PersonaServiceImpl personaService;

    @Test
    void crear_conDatosValidos_guardaYRetornaLaPersona() {
        PersonaRequest request = new PersonaRequest(
                "Mariana", "Pizarro", "mariana@correo.com", LocalDate.of(2006, 10, 14));

        when(personaRepository.existsByEmail("mariana@correo.com")).thenReturn(false);
        when(personaRepository.save(any(Persona.class))).thenAnswer(invocacion -> {
            Persona p = invocacion.getArgument(0);
            p.setId(1L);
            return p;
        });

        PersonaResponse respuesta = personaService.crear(request);

        assertNotNull(respuesta.id());
        assertEquals(1L, respuesta.id());
        assertEquals("Mariana", respuesta.nombre());
        assertEquals("mariana@correo.com", respuesta.email());
        verify(personaRepository).save(any(Persona.class));
    }

    @Test
    void crear_conEmailRepetido_lanzaEmailYaExisteYNoGuarda() {
        PersonaRequest request = new PersonaRequest(
                "Mariana", "Pizarro", "mariana@correo.com", LocalDate.of(2006, 10, 14));

        when(personaRepository.existsByEmail("mariana@correo.com")).thenReturn(true);

        assertThrows(EmailYaExisteException.class, () -> personaService.crear(request));
        verify(personaRepository, never()).save(any(Persona.class));
    }

    @Test
    void crear_conEmailEnMayusculas_loGuardaEnMinusculas() {
        PersonaRequest request = new PersonaRequest(
                "Mariana", "Pizarro", " Mariana@Correo.com ", LocalDate.of(2006, 10, 14));

        when(personaRepository.existsByEmail("mariana@correo.com")).thenReturn(false);
        when(personaRepository.save(any(Persona.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        PersonaResponse respuesta = personaService.crear(request);

        assertEquals("mariana@correo.com", respuesta.email());
    }

    @Test
    void listar_sinFiltros_retornaLaPaginaConSusMetadatos() {
        Page<Persona> pagina = new PageImpl<>(List.of(
                new Persona(2L, "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15)),
                new Persona(1L, "Santiago", "Cano", "cano@correo.com", LocalDate.of(2006, 8, 18))),
                PageRequest.of(0, 10), 2);
        when(personaRepository.findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class)))
                .thenReturn(pagina);

        PaginaResponse<PersonaResponse> respuesta = personaService.listar(
                new PersonaFiltro(null, null, null, null), PageRequest.of(0, 10));

        assertEquals(2, respuesta.content().size());
        assertEquals("Camila", respuesta.content().get(0).nombre());
        assertEquals(2, respuesta.totalElements());
        assertEquals(1, respuesta.totalPages());
        assertEquals(0, respuesta.number());
        assertEquals(10, respuesta.size());
    }

    @Test
    void listar_conFiltros_consultaElRepositorioYRetornaLosResultados() {
        Page<Persona> pagina = new PageImpl<>(List.of(
                new Persona(1L, "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15))),
                PageRequest.of(0, 10), 1);
        when(personaRepository.findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class)))
                .thenReturn(pagina);

        PaginaResponse<PersonaResponse> respuesta = personaService.listar(
                new PersonaFiltro("cam", "OSSA", 18, 30), PageRequest.of(0, 10));

        assertEquals(1, respuesta.content().size());
        assertEquals("Camila", respuesta.content().get(0).nombre());
        verify(personaRepository).findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class));
    }

    @Test
    void listar_paginaVacia_retornaContenidoVacioConTotalCero() {
        Page<Persona> vacia = new PageImpl<>(List.of(), PageRequest.of(5, 10), 0);
        when(personaRepository.findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class)))
                .thenReturn(vacia);

        PaginaResponse<PersonaResponse> respuesta = personaService.listar(
                new PersonaFiltro(null, null, null, null), PageRequest.of(5, 10));

        assertTrue(respuesta.content().isEmpty());
        assertEquals(0, respuesta.totalElements());
        assertEquals(5, respuesta.number());
    }

    @Test
    void listar_conSizeMayorAlMaximo_loLimitaA100() {
        when(personaRepository.findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        personaService.listar(new PersonaFiltro(null, null, null, null), PageRequest.of(0, 500));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(personaRepository).findAll(ArgumentMatchers.<Specification<Persona>>any(), captor.capture());
        assertEquals(100, captor.getValue().getPageSize());
    }

    @Test
    void listar_conSort_agregaIdComoUltimoCriterioDeOrden() {
        when(personaRepository.findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        personaService.listar(new PersonaFiltro(null, null, null, null),
                PageRequest.of(0, 10, Sort.by("apellido")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(personaRepository).findAll(ArgumentMatchers.<Specification<Persona>>any(), captor.capture());
        List<Sort.Order> ordenes = captor.getValue().getSort().toList();
        assertEquals(2, ordenes.size());
        assertEquals("apellido", ordenes.get(0).getProperty());
        assertEquals("id", ordenes.get(1).getProperty());
    }

    @Test
    void listar_conSortPorId_noDuplicaElIdYRespetaLaDireccion() {
        when(personaRepository.findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        personaService.listar(new PersonaFiltro(null, null, null, null),
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(personaRepository).findAll(ArgumentMatchers.<Specification<Persona>>any(), captor.capture());
        List<Sort.Order> ordenes = captor.getValue().getSort().toList();
        assertEquals(1, ordenes.size());
        assertEquals(Sort.Direction.DESC, ordenes.get(0).getDirection());
    }

    @Test
    void listar_conEdadNegativa_lanzaFiltroInvalidoYNoConsulta() {
        PersonaFiltro filtro = new PersonaFiltro(null, null, null, -20);

        assertThrows(FiltroInvalidoException.class,
                () -> personaService.listar(filtro, PageRequest.of(0, 10)));
        verify(personaRepository, never())
                .findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class));
    }

    @Test
    void listar_conEdadMinimaMayorQueLaMaxima_lanzaFiltroInvalidoYNoConsulta() {
        PersonaFiltro filtro = new PersonaFiltro(null, null, 40, 20);

        assertThrows(FiltroInvalidoException.class,
                () -> personaService.listar(filtro, PageRequest.of(0, 10)));
        verify(personaRepository, never())
                .findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class));
    }

    @Test
    void listar_conCampoDeOrdenInvalido_lanzaFiltroInvalidoYNoConsulta() {
        PersonaFiltro filtro = new PersonaFiltro(null, null, null, null);
        Pageable pageable = PageRequest.of(0, 10, Sort.by("xyz"));

        assertThrows(FiltroInvalidoException.class, () -> personaService.listar(filtro, pageable));
        verify(personaRepository, never())
                .findAll(ArgumentMatchers.<Specification<Persona>>any(), any(Pageable.class));
    }

    @Test
    void buscarPorId_existe_retornaLaPersonaMapeada() {
        when(personaRepository.findById(1L)).thenReturn(Optional.of(
                new Persona(1L, "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15))));

        PersonaResponse respuesta = personaService.buscarPorId(1L);

        assertEquals(1L, respuesta.id());
        assertEquals("Camila", respuesta.nombre());
        assertEquals("Ossa", respuesta.apellido());
        assertEquals("camila@correo.com", respuesta.email());
        assertEquals(LocalDate.of(2000, 7, 15), respuesta.fechaNacimiento());
        verify(personaRepository).findById(1L);
    }

    @Test
    void buscarPorId_noExiste_lanzaPersonaNoEncontrada() {
        when(personaRepository.findById(99L)).thenReturn(Optional.empty());

        PersonaNoEncontradaException ex = assertThrows(PersonaNoEncontradaException.class, () -> personaService.buscarPorId(99L));
        assertEquals("No existe una persona con el id 99", ex.getMessage());
        verify(personaRepository).findById(99L);
    }

    @Test
    void actualizar_conDatosValidos_actualizaYRetornaLaPersona() {
        Persona existente = new Persona(1L, "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15));
        PersonaRequest request = new PersonaRequest(
                "Camila Andrea", "Ossa Ruiz", " Camila.Andrea@Correo.com ", LocalDate.of(2000, 7, 16));

        when(personaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(personaRepository.existsByEmailAndIdNot("camila.andrea@correo.com", 1L)).thenReturn(false);
        when(personaRepository.save(any(Persona.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        PersonaResponse respuesta = personaService.actualizar(1L, request);

        assertEquals(1L, respuesta.id());
        assertEquals("Camila Andrea", respuesta.nombre());
        assertEquals("Ossa Ruiz", respuesta.apellido());
        assertEquals("camila.andrea@correo.com", respuesta.email());
        assertEquals(LocalDate.of(2000, 7, 16), respuesta.fechaNacimiento());
        verify(personaRepository).save(existente);
    }

    @Test
    void actualizar_noExiste_lanzaPersonaNoEncontradaYNoGuarda() {
        PersonaRequest request = new PersonaRequest(
                "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15));

        when(personaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PersonaNoEncontradaException.class, () -> personaService.actualizar(99L, request));
        verify(personaRepository, never()).save(any(Persona.class));
    }

    @Test
    void actualizar_conEmailDeOtraPersona_lanzaEmailYaExisteYNoGuarda() {
        Persona existente = new Persona(1L, "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15));
        PersonaRequest request = new PersonaRequest(
                "Camila", "Ossa", "santiago@correo.com", LocalDate.of(2000, 7, 15));

        when(personaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(personaRepository.existsByEmailAndIdNot("santiago@correo.com", 1L)).thenReturn(true);

        assertThrows(EmailYaExisteException.class, () -> personaService.actualizar(1L, request));
        verify(personaRepository, never()).save(any(Persona.class));
    }

    @Test
    void eliminar_existe_eliminaLaPersona() {
        Persona existente = new Persona(1L, "Camila", "Ossa", "camila@correo.com", LocalDate.of(2000, 7, 15));
        when(personaRepository.findById(1L)).thenReturn(Optional.of(existente));

        personaService.eliminar(1L);

        verify(personaRepository).delete(existente);
    }

    @Test
    void eliminar_noExiste_lanzaPersonaNoEncontradaYNoElimina() {
        when(personaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PersonaNoEncontradaException.class, () -> personaService.eliminar(99L));
        verify(personaRepository, never()).delete(any(Persona.class));
    }
}
