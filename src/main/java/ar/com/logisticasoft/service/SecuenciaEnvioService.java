package ar.com.logisticasoft.service;

import ar.com.logisticasoft.entity.Transportista;

public interface SecuenciaEnvioService {
	String generarNumeroSeguimiento(Transportista transportista);
}
