package co.ceiba.gestionpersonas.service;

import co.ceiba.gestionpersonas.dto.PaginaResponse;
import co.ceiba.gestionpersonas.dto.PersonaFiltro;
import co.ceiba.gestionpersonas.dto.PersonaRequest;
import co.ceiba.gestionpersonas.dto.PersonaResponse;
import org.springframework.data.domain.Pageable;

public interface PersonaService {

    PersonaResponse crear(PersonaRequest request);

    PaginaResponse<PersonaResponse> listar(PersonaFiltro filtro, Pageable pageable);

    PersonaResponse buscarPorId(Long id);

    PersonaResponse actualizar(Long id, PersonaRequest request);

    void eliminar(Long id);
}
