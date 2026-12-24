package med.voll.api.domain.demo;

public record DemoSeedResponse(
        boolean populated,
        long medicos,
        long pacientes,
        long consultas,
        long usuarios,
        String message) {
}
