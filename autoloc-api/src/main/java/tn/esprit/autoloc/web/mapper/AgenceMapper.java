
package tn.esprit.autoloc.web.mapper;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {EmployeMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface AgenceMapper {

    @Mapping(
            target = "nbEmployes",
            expression = "java(agence.getEmployes() == null ? 0 : agence.getEmployes().size())"
    )
    AgenceDto toDto(Agence agence);

    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "id", ignore = true)
    Agence toEntity(AgenceDto agenceDto);

    List<AgenceDto> toDtoList(List<Agence> agences);

    List<Agence> toEntityList(List<AgenceDto> agenceDtos);
}
