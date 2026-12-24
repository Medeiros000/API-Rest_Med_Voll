package med.voll.api.controller;

import med.voll.api.domain.portal.DoctorShiftResponse;
import med.voll.api.model.Usuario;
import med.voll.api.service.DoctorShiftService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medico/me/turno")
public class DoctorShiftController {

    private final DoctorShiftService shiftService;

    public DoctorShiftController(DoctorShiftService shiftService) {
        this.shiftService = shiftService;
    }

    @GetMapping
    public DoctorShiftResponse current(@AuthenticationPrincipal Usuario usuario) {
        return shiftService.current(usuario);
    }

    @PostMapping("/iniciar")
    public DoctorShiftResponse start(@AuthenticationPrincipal Usuario usuario) {
        return shiftService.start(usuario);
    }

    @PostMapping("/encerrar")
    public DoctorShiftResponse end(@AuthenticationPrincipal Usuario usuario) {
        return shiftService.end(usuario);
    }
}
