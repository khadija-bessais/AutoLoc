package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContratMapper {

    ContratDto toDto(Contrat contrat);

    @Mapping(target = "paiements", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    Contrat toEntity(ContratDto contratDto);

    List<ContratDto> toDtoList(List<Contrat> contrats);

    List<Contrat> toEntityList(List<ContratDto> contratDtos);
}
