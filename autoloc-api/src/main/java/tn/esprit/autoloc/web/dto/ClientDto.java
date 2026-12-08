package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {

    private Long idClient;

    @NotBlank(message = "Le nom du client est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom du client est obligatoire.")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Format d'email invalide.")
    private String email;

    @NotBlank(message = "Le téléphone est obligatoire.")
    @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Le numéro de téléphone est invalide.")
    private String telephone;

    @NotBlank(message = "Le numéro de permis est obligatoire.")
    @Size(max = 30, message = "Le numéro de permis ne doit pas dépasser 30 caractères.")
    private String numPermis;

    @PastOrPresent(message = "La date d'inscription ne peut pas être dans le futur.")
    private LocalDate dateInscription;
}
