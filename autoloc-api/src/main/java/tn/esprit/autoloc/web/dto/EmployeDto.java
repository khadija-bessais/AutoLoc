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
public class EmployeDto {

    private Long idEmploye;

    @NotBlank(message = "Le nom de l'employé est obligatoire.")
    @Size(max = 100, message = "Le nom de l'employé ne doit pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom de l'employé est obligatoire.")
    @Size(max = 100, message = "Le prénom de l'employé ne doit pas dépasser 100 caractères.")
    private String prenom;
}
