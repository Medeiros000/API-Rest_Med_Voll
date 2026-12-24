package med.voll.api.service;

import jakarta.mail.MessagingException;
import med.voll.api.model.Consulta;
import med.voll.api.model.Paciente;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class NotificationEmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    public NotificationEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void patientRegistered(Paciente paciente) {
        send(paciente.getEmail(), "Bem-vindo à Voll.med", "mail/patient-welcome.html",
                Map.of("name", paciente.getNome()));
    }

    public void appointmentScheduled(Consulta consulta) {
        sendAppointment(consulta, "Consulta confirmada", "mail/appointment-confirmed.html");
    }

    public void appointmentCancelled(Consulta consulta) {
        sendAppointment(consulta, "Cancelamento de consulta", "mail/appointment-cancelled.html");
    }

    public void appointmentRescheduled(Consulta consulta) {
        sendAppointment(consulta, "Alteração de consulta", "mail/appointment-rescheduled.html");
    }

    private void sendAppointment(Consulta consulta, String subject, String template) {
        send(
                consulta.getPaciente().getEmail(),
                subject,
                template,
                Map.of(
                        "name", consulta.getPaciente().getNome(),
                        "doctor", consulta.getMedico().getNome(),
                        "specialty", consulta.getEspecialidade(),
                        "date", consulta.getData(),
                        "time", consulta.getHora()));
    }

    private void send(String recipient, String subject, String template, Map<String, String> values) {
        String html = readTemplate(template);
        for (var entry : values.entrySet()) {
            html = html.replace("{{" + entry.getKey() + "}}", HtmlUtils.htmlEscape(entry.getValue()));
        }

        var message = mailSender.createMimeMessage();
        try {
            var helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html, true);
        } catch (MessagingException exception) {
            throw new IllegalStateException("Não foi possível preparar o e-mail de notificação.", exception);
        }
        mailSender.send(message);
    }

    private String readTemplate(String template) {
        try (var input = new ClassPathResource("templates/" + template).getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Template de e-mail não encontrado: " + template, exception);
        }
    }
}
