package med.voll.api.controller;

import med.voll.api.model.Medico;
import med.voll.api.service.MedicoService;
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
class MedicoControllerTest {

    @Mock
    private MedicoService service;

    @InjectMocks
    private MedicoController controller;

    @Test
    void buscarUsesCrmSearchForNumericTerm() {
        Pageable pageable = PageRequest.of(0, 30);
        when(service.buscarMedicoPorCrm(12345L, pageable))
                .thenReturn(new PageImpl<>(List.of()));

        var response = controller.buscar("12345", pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).buscarMedicoPorCrm(12345L, pageable);
        verifyNoMoreInteractions(service);
    }

    @Test
    void buscarUsesNameAndSpecialtySearchForTextTerm() {
        Pageable pageable = PageRequest.of(0, 30);
        when(service.procurarMedico("cardiologia", pageable))
                .thenReturn(new PageImpl<>(List.of()));

        var response = controller.buscar("cardiologia", pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service).procurarMedico("cardiologia", pageable);
        verifyNoMoreInteractions(service);
    }
}
