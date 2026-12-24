package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.domain.admin.DoctorReassignmentRequest;
import med.voll.api.domain.admin.OperationalDashboardResponse;
import med.voll.api.domain.admin.PriorityUpdateRequest;
import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.enums.Andamento;
import med.voll.api.service.AdminOperationsService;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/api/admin")
public class AdminOperationsController {

    private final AdminOperationsService operationsService;

    public AdminOperationsController(AdminOperationsService operationsService) {
        this.operationsService = operationsService;
    }

    @GetMapping("/dashboard")
    public OperationalDashboardResponse dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return operationsService.dashboard(data == null ? LocalDate.now() : data);
    }

    @GetMapping("/consultas")
    public List<PortalAppointment> appointments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) Long medicoId,
            @RequestParam(required = false) Andamento andamento,
            @RequestParam(required = false) Boolean prioritario) {
        return operationsService.appointments(data, medicoId, andamento, prioritario);
    }

    @PatchMapping("/consultas/{id}/prioridade")
    public PortalAppointment priority(
            @PathVariable Long id,
            @RequestBody @Valid PriorityUpdateRequest request) {
        return operationsService.setPriority(id, request);
    }

    @PatchMapping("/consultas/{id}/medico")
    public PortalAppointment reassign(
            @PathVariable Long id,
            @RequestBody @Valid DoctorReassignmentRequest request) {
        return operationsService.reassignDoctor(id, request);
    }
}
