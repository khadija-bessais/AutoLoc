package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDto {

    private Long idVehicule;

    @NotBlank(message = "L'immatriculation est obligatoire.")
    @Size(max = 20, message = "L'immatriculation ne doit pas dépasser 20 caractères.")
    private String immatriculation;

    @NotBlank(message = "La marque est obligatoire.")
    @Size(max = 50, message = "La marque ne doit pas dépasser 50 caractères.")
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire.")
    @Size(max = 50, message = "Le modèle ne doit pas dépasser 50 caractères.")
    private String modele;

    @NotBlank(message = "La catégorie est obligatoire.")
    @Size(max = 50, message = "La catégorie ne doit pas dépasser 50 caractères.")
    private String categorie;

    @NotBlank(message = "Le statut est obligatoire.")
    @Size(max = 50, message = "Le statut ne doit pas dépasser 50 caractères.")
    private String statut;

    @NotNull(message = "Le tarif journalier est obligatoire.")
    @Positive(message = "Le tarif journalier doit être strictement positif.")
    private Double tarifJournalier;

    private Long agenceId;
}
