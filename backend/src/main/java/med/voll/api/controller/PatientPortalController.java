package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.domain.portal.AppointmentBookingRequest;
import med.voll.api.domain.portal.AppointmentRescheduleRequest;
import med.voll.api.domain.portal.PatientSatisfactionRequest;
import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.model.Usuario;
import med.voll.api.service.PatientPortalService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/paciente/me/consultas")
public class PatientPortalController {

    private final PatientPortalService patientPortalService;

    public PatientPortalController(PatientPortalService patientPortalService) {
        this.patientPortalService = patientPortalService;
    }

    @GetMapping
    public List<PortalAppointment> appointments(@AuthenticationPrincipal Usuario usuario) {
        return patientPortalService.listAppointments(usuario);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PortalAppointment book(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody @Valid AppointmentBookingRequest request) {
        return patientPortalService.book(usuario, request);
    }

    @DeleteMapping("/{id}")
    public PortalAppointment cancel(@AuthenticationPrincipal Usuario usuario, @PathVariable Long id) {
        return patientPortalService.cancel(usuario, id);
    }

    @PatchMapping("/{id}/remarcar")
    public PortalAppointment reschedule(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id,
            @RequestBody @Valid AppointmentRescheduleRequest request) {
        return patientPortalService.reschedule(usuario, id, request);
    }

    @PostMapping("/{id}/avaliacao")
    public PortalAppointment evaluate(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id,
            @RequestBody @Valid PatientSatisfactionRequest request) {
        return patientPortalService.evaluate(usuario, id, request);
    }
}
