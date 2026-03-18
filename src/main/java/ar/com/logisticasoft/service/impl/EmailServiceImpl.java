package ar.com.logisticasoft.service.impl;

import java.util.Properties;

import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import ar.com.logisticasoft.entity.EmailError;
import ar.com.logisticasoft.entity.Transportista;
import ar.com.logisticasoft.repository.EmailErrorRepository;
import ar.com.logisticasoft.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService{
	
	private final EmailErrorRepository emailErrorRepository;
	
	public EmailServiceImpl(EmailErrorRepository emailErrorRepository) {
		this.emailErrorRepository = emailErrorRepository;
	}

	@Override
	public void enviarMail(Transportista transportista, String destinatario, String asunto, String cuerpo) {
		
        try {
            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
            mailSender.setHost(transportista.getSmtpHost());
            mailSender.setPort(transportista.getSmtpPort());
            mailSender.setUsername(transportista.getSmtpUsername());
            mailSender.setPassword(transportista.getSmtpPassword());

            Properties props = mailSender.getJavaMailProperties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(transportista.getEmail());
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(cuerpo, false); // false = texto plano, true = HTML

            mailSender.send(message);

            log.info("Correo enviado exitosamente a {} desde {}", destinatario, transportista.getEmail());

        } catch (MessagingException e) {
            log.error("Error al enviar correo a {}: {}", destinatario, e.getMessage());
            EmailError error = new EmailError();
            error.setDestinatario(destinatario);
            error.setAsunto(asunto);
            error.setMensajeError(e.getMessage());
            emailErrorRepository.save(error);
        }				
	}
}
