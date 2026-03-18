package ar.com.logisticasoft.service;

import ar.com.logisticasoft.entity.Transportista;

public interface EmailService {
	void enviarMail(Transportista transportista, String destinatario, String asunto, String cuerpo);
}
