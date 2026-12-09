
package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgenceDto {

    private Long idAgence;

    @NotBlank(message = "Le nom de l'agence est obligatoire.")
    @Size(max = 100, message = "Le nom de l'agence ne doit pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "L'adresse de l'agence est obligatoire.")
    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères.")
    private String adresse;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Le numéro de téléphone est invalide (8 à 20 caractères).")
    private String telephone;

    @NotBlank(message = "La ville est obligatoire.")
    @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères.")
    private String ville;

    @Min(value = 0, message = "L'effectif ne peut pas être négatif.")
    private Integer effectif;

    private Integer nbEmployes;

    private List<@Valid EmployeDto> employes;
}
