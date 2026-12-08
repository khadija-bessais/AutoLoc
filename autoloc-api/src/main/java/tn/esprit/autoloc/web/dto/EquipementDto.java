package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipementDto {

    private Long idEquipement;

    @NotBlank(message = "Le nom de l'équipement est obligatoire.")
    @Size(max = 100, message = "Le nom de l'équipement ne doit pas dépasser 100 caractères.")
    private String nom;
}
