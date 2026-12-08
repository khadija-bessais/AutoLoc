package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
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
public class MaintenanceDto {

    private Long idMaintenance;

    @NotNull(message = "La date de maintenance est obligatoire.")
    private LocalDate dateMaintenance;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères.")
    private String description;

    @NotNull(message = "Le coût est obligatoire.")
    @PositiveOrZero(message = "Le coût doit être positif ou nul.")
    private Double cout;

    private Long vehiculeId;
}
