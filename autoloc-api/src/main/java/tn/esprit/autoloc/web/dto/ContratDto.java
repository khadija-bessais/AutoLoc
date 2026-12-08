package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContratDto {

    private Long idContrat;

    @NotNull(message = "La date de signature est obligatoire.")
    private LocalDate dateSignature;

    @NotNull(message = "Le montant total est obligatoire.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant total doit être strictement positif.")
    private BigDecimal montantTotal;

    private Boolean valide;
}
