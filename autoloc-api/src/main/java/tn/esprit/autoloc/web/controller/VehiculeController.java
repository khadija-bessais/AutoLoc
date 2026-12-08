package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @GetMapping
    public List<VehiculeDto> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @GetMapping("/{id}")
    public VehiculeDto findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto create(@Valid @RequestBody VehiculeDto vehiculeDto) {
        Vehicule created = vehiculeService.create(vehiculeMapper.toEntity(vehiculeDto));
        if (vehiculeDto.getAgenceId() != null) {
            created = vehiculeService.affecterAgence(created.getIdVehicule(), vehiculeDto.getAgenceId());
        }
        return vehiculeMapper.toDto(created);
    }

    @PutMapping("/{id}")
    public VehiculeDto update(@PathVariable Long id, @Valid @RequestBody VehiculeDto vehiculeDto) {
        Vehicule updated = vehiculeService.update(id, vehiculeMapper.toEntity(vehiculeDto));
        if (vehiculeDto.getAgenceId() != null) {
            updated = vehiculeService.affecterAgence(updated.getIdVehicule(), vehiculeDto.getAgenceId());
        }
        return vehiculeMapper.toDto(updated);
    }

    @PutMapping("/{id}/desaffecter")
    public VehiculeDto desaffecter(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.desaffecterAgence(id));
    }

    @PutMapping("/{idVehicule}/affecter/{idAgence}")
    public VehiculeDto affecter(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return vehiculeMapper.toDto(vehiculeService.affecterAgence(idVehicule, idAgence));
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDto affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(vehiculeService.affecterEquipement(idVehicule, idEquipement));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @GetMapping("/tarif-min")
    public List<VehiculeDto> findByTarifMin(@RequestParam Double tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifJournalierGreaterThanEqual(tarif));
    }

    @GetMapping("/immatriculation")
    public VehiculeDto findByImmatriculation(@RequestParam String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }

    @GetMapping("/agence-effectif")
    public List<VehiculeDto> findByAgenceEffectif(@RequestParam int effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByAgenceEffectifGreaterThanEqual(effectif));
    }

    @GetMapping("/marques")
    public List<String> findAllMarques() {
        return vehiculeService.findAllMarques();
    }

    @GetMapping("/tarif-above-average")
    public List<VehiculeDto> findWithTarifAboveAverage() {
        return vehiculeMapper.toDtoList(vehiculeService.findWithTarifAboveAverage());
    }

    @PostMapping("/default")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto createDefault() {
        return vehiculeMapper.toDto(vehiculeService.createDefaultVehicule());
    }
}
