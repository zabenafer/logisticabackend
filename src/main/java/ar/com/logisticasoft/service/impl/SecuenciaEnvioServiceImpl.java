package ar.com.logisticasoft.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.com.logisticasoft.entity.SecuenciaEnvio;
import ar.com.logisticasoft.entity.Transportista;
import ar.com.logisticasoft.repository.SecuenciaEnvioRepository;
import ar.com.logisticasoft.service.SecuenciaEnvioService;

@Service
public class SecuenciaEnvioServiceImpl implements SecuenciaEnvioService {

    private final SecuenciaEnvioRepository secuenciaEnvioRepository;

    public SecuenciaEnvioServiceImpl(SecuenciaEnvioRepository secuenciaEnvioRepository) {
        this.secuenciaEnvioRepository = secuenciaEnvioRepository;
    }
    
	@Override
    @Transactional
	public String generarNumeroSeguimiento(Transportista transportista) {
		SecuenciaEnvio secuencia = secuenciaEnvioRepository
				.findByTransportistaId(transportista.getId())
				.orElseGet(() -> {
					SecuenciaEnvio nueva = new SecuenciaEnvio();
					nueva.setTransportista(transportista);
					nueva.setUltimoNumero(0L);
					nueva.setPrefijo(transportista.getPrefijoSeguimiento());
					return secuenciaEnvioRepository.save(nueva);
				});
        Long siguiente = secuencia.getUltimoNumero() + 1;
        secuencia.setUltimoNumero(siguiente);
        secuenciaEnvioRepository.save(secuencia);

        // Formato: PREFIJO + 00000001
        String numeroFormateado = String.format("%08d", siguiente);

        return transportista.getPrefijoSeguimiento() + numeroFormateado;
    }
}
