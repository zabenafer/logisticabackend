package ar.com.logisticasoft.mapper;

import org.mapstruct.*;

import ar.com.logisticasoft.dto.ProvinciaDTO;
import ar.com.logisticasoft.entity.Pais;
import ar.com.logisticasoft.entity.Provincia;

@Mapper(componentModel = "spring")
public interface ProvinciaMapper {
	
  @Mappings({
	    @Mapping(source = "pais.id",     target = "paisId"),
	    @Mapping(source = "pais.nombre", target = "pais")
	  })
	  ProvinciaDTO toDto(Provincia e);

	  @Mapping(source = "paisId", target = "pais", qualifiedByName = "fromPaisId")
	  Provincia toEntity(ProvinciaDTO dto);

	  @Named("fromPaisId")
	  public static Pais fromPaisId(Long id) {
	    if (id == null) return null;
	    Pais p = new Pais();
	    p.setId(id);
	    return p;
	  }
}
