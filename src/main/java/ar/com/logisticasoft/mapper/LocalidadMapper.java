package ar.com.logisticasoft.mapper;

import org.mapstruct.*;

import ar.com.logisticasoft.dto.LocalidadDTO;
import ar.com.logisticasoft.entity.Localidad;
import ar.com.logisticasoft.entity.Provincia;

@Mapper(componentModel = "spring")
public interface LocalidadMapper {
  @Mappings({
	    @Mapping(source = "provincia.id",           target = "provinciaId"),
	    @Mapping(source = "provincia.nombre",       target = "provincia"),
	    @Mapping(source = "provincia.pais.id",      target = "paisId"),
	    @Mapping(source = "provincia.pais.nombre",  target = "pais")
	  })
	  LocalidadDTO toDto(Localidad e);

	  @Mapping(source = "provinciaId", target = "provincia", qualifiedByName = "fromProvId")
	  Localidad toEntity(LocalidadDTO dto);

	  @Named("fromProvId")
	  public static Provincia fromProvId(Long id) {
	    if (id == null) return null;
	    Provincia p = new Provincia();
	    p.setId(id);
	    return p;
	  }
}
