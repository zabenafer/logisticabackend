package ar.com.logisticasoft.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import ar.com.logisticasoft.dto.TransportistaDTO;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.entity.Transportista;

@Mapper(componentModel = "spring")
public interface TransportistaMapper {

    @Mapping(source = "localidad.id", target = "localidadId")
    @Mapping(source = "localidad.nombre", target = "localidad")
    @Mapping(source = "localidad.provincia.nombre", target = "provincia")
    @Mapping(source = "localidad.provincia.pais.nombre", target = "pais")
    TransportistaDTO toDTO(Transportista transportista);

    @Mapping(source = "localidadId", target = "localidad", qualifiedByName = "mapLocalidadFromId")
    Transportista toEntity(TransportistaDTO dto);

    @Named("mapLocalidadFromId")
    default Localidad mapLocalidadFromId(Long id) {
        if (id == null) return null;
        Localidad l = new Localidad();
        l.setId(id);
        return l;
    }
}
