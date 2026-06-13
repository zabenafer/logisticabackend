package ar.com.logisticasoft.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import ar.com.logisticasoft.dto.ClienteEnvioResumenDTO;
import ar.com.logisticasoft.dto.EnvioDTO;
import ar.com.logisticasoft.entity.Cliente;
import ar.com.logisticasoft.entity.Envio;
import ar.com.logisticasoft.entity.EstadoEnvio;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.entity.Transportista;

@Mapper(componentModel = "spring", uses = {EnvioEventoMapper.class})
public interface EnvioMapper {

    // Entity → DTO completo
    @Mapping(source = "nroSeguimiento", target = "nroSeguimiento")
    @Mapping(source = "cantidad", target = "cantidad")
    @Mapping(source = "precio", target = "precio")
    @Mapping(source = "cliente.id", target = "clienteId")
    @Mapping(source = "cliente.nombre", target = "clienteNombre")
    @Mapping(source = "transportista.id", target = "transportistaId")
    @Mapping(source = "transportista.nombreEmpresa", target = "nombreEmpresa")
    @Mapping(source = "estadoActual.id", target = "estadoId")
    @Mapping(source = "estadoActual.nombre", target = "estadoActual")
    @Mapping(source = "localidadOrigen.id", target = "localidadOrigenId")
    @Mapping(source = "localidadOrigen.nombre", target = "localidadOrigen")
    @Mapping(source = "localidadOrigen.provincia.nombre", target = "provinciaOrigen")
    @Mapping(source = "localidadOrigen.provincia.pais.nombre", target = "paisOrigen")
    @Mapping(source = "localidadDestino.id", target = "localidadDestinoId")
    @Mapping(source = "localidadDestino.nombre", target = "localidadDestino")
    @Mapping(source = "localidadDestino.provincia.nombre", target = "provinciaDestino")
    @Mapping(source = "localidadDestino.provincia.pais.nombre", target = "paisDestino")
    EnvioDTO toDTO(Envio envio);

    // Entity → DTO resumen para dashboard cliente
    @Mapping(source = "estadoActual.nombre", target = "estadoActual")
    @Mapping(source = "transportista.nombreEmpresa", target = "nombreEmpresa")
    @Mapping(source = "localidadOrigen.nombre", target = "localidadOrigen")
    @Mapping(source = "localidadOrigen.provincia.nombre", target = "provinciaOrigen")
    @Mapping(source = "localidadDestino.nombre", target = "localidadDestino")
    @Mapping(source = "localidadDestino.provincia.nombre", target = "provinciaDestino")
    ClienteEnvioResumenDTO toClienteResumenDTO(Envio envio);

    // DTO → Entity
    @Mapping(target = "nroSeguimiento", ignore = true)
    @Mapping(source = "clienteId", target = "cliente", qualifiedByName = "mapClienteFromId")
    @Mapping(source = "transportistaId", target = "transportista", qualifiedByName = "mapTransportistaFromId", ignore = true)
    @Mapping(source = "estadoId", target = "estadoActual", qualifiedByName = "mapEstadoFromId")
    @Mapping(source = "localidadOrigenId", target = "localidadOrigen", qualifiedByName = "mapLocalidadFromId")
    @Mapping(source = "localidadDestinoId", target = "localidadDestino", qualifiedByName = "mapLocalidadFromId")
    Envio toEntity(EnvioDTO dto);

    @Named("mapClienteFromId")
    default Cliente mapClienteFromId(Long id) {
        if (id == null) return null;
        Cliente c = new Cliente();
        c.setId(id);
        return c;
    }

    @Named("mapTransportistaFromId")
    default Transportista mapTransportistaFromId(Long id) {
        if (id == null) return null;
        Transportista t = new Transportista();
        t.setId(id);
        return t;
    }

    @Named("mapEstadoFromId")
    default EstadoEnvio mapEstadoFromId(Long id) {
        if (id == null) return null;
        EstadoEnvio e = new EstadoEnvio();
        e.setId(id);
        return e;
    }

    @Named("mapLocalidadFromId")
    default Localidad mapLocalidadFromId(Long id) {
        if (id == null) return null;
        Localidad l = new Localidad();
        l.setId(id);
        return l;
    }
}