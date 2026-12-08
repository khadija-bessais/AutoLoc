package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDto;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @GetMapping
    public List<ContratDto> findAll() {
        return contratMapper.toDtoList(contratService.findAll());
    }

    @GetMapping("/{id}")
    public ContratDto findById(@PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDto create(@Valid @RequestBody ContratDto contratDto) {
        Contrat created = contratService.create(contratMapper.toEntity(contratDto));
        return contratMapper.toDto(created);
    }

    @PutMapping("/{id}")
    public ContratDto update(@PathVariable Long id, @Valid @RequestBody ContratDto contratDto) {
        Contrat updated = contratService.update(id, contratMapper.toEntity(contratDto));
        return contratMapper.toDto(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }

    @GetMapping("/annee-en-cours")
    public List<ContratDto> findContratsAnneeEnCours() {
        return contratMapper.toDtoList(contratService.findContratsAnneeEnCours());
    }
}
