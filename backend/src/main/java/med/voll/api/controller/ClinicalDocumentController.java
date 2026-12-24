package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.domain.portal.ClinicalDocumentRequest;
import med.voll.api.domain.portal.ClinicalDocumentResponse;
import med.voll.api.model.Usuario;
import med.voll.api.service.ClinicalDocumentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ClinicalDocumentController {

    private final ClinicalDocumentService documentService;

    public ClinicalDocumentController(ClinicalDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/api/medico/me/consultas/{id}/documentos")
    public ClinicalDocumentResponse create(
            @AuthenticationPrincipal Usuario user,
            @PathVariable Long id,
            @RequestBody @Valid ClinicalDocumentRequest request) {
        return documentService.create(user, id, request);
    }

    @GetMapping("/api/medico/me/consultas/{id}/documentos")
    public List<ClinicalDocumentResponse> doctorDocuments(
            @AuthenticationPrincipal Usuario user,
            @PathVariable Long id) {
        return documentService.doctorDocuments(user, id);
    }

    @GetMapping("/api/paciente/me/documentos")
    public List<ClinicalDocumentResponse> patientDocuments(@AuthenticationPrincipal Usuario user) {
        return documentService.patientDocuments(user);
    }
}
