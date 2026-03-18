package ar.com.logisticasoft.mapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import ar.com.logisticasoft.dto.ClienteDTO;
import ar.com.logisticasoft.entity.Cliente;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.entity.Transportista;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

	// 🔹 Entity → DTO
	@Mapping(source = "localidad.id", target = "localidadId")
    @Mapping(source = "localidad.nombre", target = "localidad")
    @Mapping(source = "localidad.provincia.nombre", target = "provincia")
    @Mapping(source = "localidad.provincia.pais.nombre", target = "pais")
	@Mapping(source = "transportista.id", target = "transportistaId")
    ClienteDTO toDTO(Cliente cliente);

    @Mapping(source = "localidadId", target = "localidad", qualifiedByName = "mapLocalidadFromId")
    @Mapping(source = "transportistaId", target = "transportista", qualifiedByName = "mapTransportistaFromId", ignore = true)
    Cliente toEntity(ClienteDTO dto);

    // 👇 ayuda: crea una Localidad solo con el ID
    @Named("mapLocalidadFromId")
    default Localidad mapLocalidadFromId(Long id) {
        if (id == null) return null;
        Localidad l = new Localidad();
        l.setId(id);
        return l;
    }
    
    @Named("mapTransportistaFromId")
    default Transportista mapTransportistaFromId(Long id) {
        if (id == null) return null;
        Transportista t = new Transportista();
        t.setId(id);
        return t;
    }
}