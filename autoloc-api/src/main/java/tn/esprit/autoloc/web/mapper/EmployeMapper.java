package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeMapper {

    EmployeDto toDto(Employe employe);

    @Mapping(target = "agence", ignore = true)
    Employe toEntity(EmployeDto employeDto);

    List<EmployeDto> toDtoList(List<Employe> employes);

    List<Employe> toEntityList(List<EmployeDto> employeDtos);
}
