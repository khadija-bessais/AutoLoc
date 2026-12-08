package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDto {

    private Long idReservation;

    @NotNull(message = "La date de début est obligatoire.")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire.")
    private LocalDate dateFin;

    @NotNull(message = "L'identifiant du véhicule est obligatoire.")
    private Long vehiculeId;

    @NotNull(message = "L'identifiant du client est obligatoire.")
    private Long clientId;

    private Long contratId;
}
