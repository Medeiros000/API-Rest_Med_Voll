package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.domain.portal.AppointmentUpdateRequest;
import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.domain.admin.PriorityUpdateRequest;
import med.voll.api.model.Usuario;
import med.voll.api.service.DoctorPortalService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/medico/me/consultas")
public class DoctorPortalController {

    private final DoctorPortalService doctorPortalService;

    public DoctorPortalController(DoctorPortalService doctorPortalService) {
        this.doctorPortalService = doctorPortalService;
    }

    @GetMapping
    public List<PortalAppointment> agenda(
            @AuthenticationPrincipal Usuario usuario,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return doctorPortalService.agenda(usuario, data == null ? LocalDate.now() : data);
    }

    @PatchMapping("/{id}")
    public PortalAppointment update(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id,
            @RequestBody @Valid AppointmentUpdateRequest request) {
        return doctorPortalService.update(usuario, id, request);
    }

    @PatchMapping("/{id}/prioridade")
    public PortalAppointment priority(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id,
            @RequestBody @Valid PriorityUpdateRequest request) {
        return doctorPortalService.setPriority(usuario, id, request);
    }
}
