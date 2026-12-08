package tn.esprit.autoloc.repository.dto;

public record AgenceVehiculeCountDto(
        Long idAgence,
        String nom,
        String ville,
        Long nombreVehicules
) {
}
