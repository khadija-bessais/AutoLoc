package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaiementDto {

    private Long idPaiement;

    @NotNull(message = "Le montant du paiement est obligatoire.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit être strictement positif.")
    private BigDecimal montant;

    @NotNull(message = "La date de paiement est obligatoire.")
    private LocalDate datePaiement;

    @NotNull(message = "Le mode de paiement est obligatoire.")
    private ModePaiement modePaiement;

    private Long contratId;
}
