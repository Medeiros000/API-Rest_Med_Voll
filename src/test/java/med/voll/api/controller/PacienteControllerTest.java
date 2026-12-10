package med.voll.api.controller;

import med.voll.api.model.Paciente;
import med.voll.api.service.PacienteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteControllerTest {

    @Mock
    private PacienteService service;

    @InjectMocks
    private PacienteController controller;

    @Test
    void detalharUsesCpfSearchForNumericTerm() {
        Pageable pageable = PageRequest.of(0, 20);
        when(service.findAllByCpfStartingWith("12345678901", pageable))
                .thenReturn(new PageImpl<>(List.of()));

        var response = controller.detalhar("12345678901", pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).findAllByCpfStartingWith("12345678901", pageable);
        verifyNoMoreInteractions(service);
    }

    @Test
    void detalharUsesNameSearchForTextTerm() {
        Pageable pageable = PageRequest.of(0, 20);
        when(service.findAllByNomeContains("Ana", pageable))
                .thenReturn(new PageImpl<>(List.of()));

        var response = controller.detalhar("Ana", pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).findAllByNomeContains("Ana", pageable);
        verifyNoMoreInteractions(service);
    }
}
