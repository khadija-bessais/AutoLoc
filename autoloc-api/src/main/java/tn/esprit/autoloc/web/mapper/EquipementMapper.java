package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EquipementMapper {

    EquipementDto toDto(Equipement equipement);

    @Mapping(target = "vehicules", ignore = true)
    Equipement toEntity(EquipementDto equipementDto);

    List<EquipementDto> toDtoList(List<Equipement> equipements);

    List<Equipement> toEntityList(List<EquipementDto> equipementDtos);
}
