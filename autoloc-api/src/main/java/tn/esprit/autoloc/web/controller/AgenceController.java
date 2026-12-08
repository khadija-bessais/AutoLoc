package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDto;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulationService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final IAgenceSimulationService simulationService;
    private final AgenceMapper agenceMapper;

    @GetMapping
    public List<AgenceDto> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("/{id}")
    public AgenceDto findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDto create(@Valid @RequestBody AgenceDto agenceDto) {
        Agence created = agenceService.create(agenceMapper.toEntity(agenceDto));
        return agenceMapper.toDto(created);
    }

    @PutMapping("/{id}")
    public AgenceDto update(@PathVariable Long id, @Valid @RequestBody AgenceDto agenceDto) {
        Agence updated = agenceService.update(id, agenceMapper.toEntity(agenceDto));
        return agenceMapper.toDto(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @GetMapping(value = "/{id}/simuler", produces = "text/plain;charset=UTF-8")
    public String simuler(@PathVariable Long id,
                          @RequestParam int jours,
                          @RequestParam VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return simulationService.simuler(agence, jours, offre);
    }

    @PutMapping("/{id}/employes")
    public AgenceDto ajouterEmployes(@PathVariable Long id, @Valid @RequestBody AgenceDto agenceDto) {
        Agence updated = agenceService.ajouterEmployes(id, agenceMapper.toEntity(agenceDto));
        return agenceMapper.toDto(updated);
    }

    @GetMapping("/nom")
    public AgenceDto findByNom(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    @GetMapping("/adresse")
    public List<AgenceDto> findByAdresseContaining(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContaining(adresse));
    }

    @GetMapping("/vehicules-count")
    public List<AgenceVehiculeCountDto> findAgencesWithVehiculeCount() {
        return agenceService.findAgencesWithVehiculeCount();
    }
}
