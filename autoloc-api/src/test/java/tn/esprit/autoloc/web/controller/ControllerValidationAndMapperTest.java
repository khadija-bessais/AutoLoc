package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDto;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulationService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.GlobalExceptionHandler;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.web.mapper.AgenceMapperImpl;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.EmployeMapper;
import tn.esprit.autoloc.web.mapper.EquipementMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ControllerValidationAndMapperTest {

    @Mock
    IAgenceService agenceService;
    @Mock
    IAgenceSimulationService simulationService;
    @Mock
    IVehiculeService vehiculeService;
    @Mock
    IEquipementService equipementService;
    @Mock
    IContratService contratService;

    private LocalValidatorFactoryBean validator;
    private MockMvc mockMvc;

    private final EmployeMapper employeMapper = Mappers.getMapper(EmployeMapper.class);
    private final AgenceMapper agenceMapper = new AgenceMapperImpl(employeMapper);
    private final VehiculeMapper vehiculeMapper = Mappers.getMapper(VehiculeMapper.class);
    private final EquipementMapper equipementMapper = Mappers.getMapper(EquipementMapper.class);
    private final ContratMapper contratMapper = Mappers.getMapper(ContratMapper.class);

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new AgenceController(agenceService, simulationService, agenceMapper),
                        new VehiculeController(vehiculeService, vehiculeMapper),
                        new EquipementController(equipementService, equipementMapper),
                        new ContratController(contratService, contratMapper)
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void mappersConvertEntitiesAndLists() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");
        agence.setTelephone("71100200");
        agence.setVille("Tunis");

        AgenceDto agenceDto = agenceMapper.toDto(agence);
        assertEquals("Tunis", agenceDto.getNom());
        assertEquals(1, agenceMapper.toDtoList(List.of(agence)).size());

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(5L);
        vehicule.setImmatriculation("123TU4567");
        vehicule.setMarque("Toyota");
        vehicule.setModele("Yaris");
        vehicule.setCategorie("CITADINE");
        vehicule.setStatut("DISPONIBLE");
        vehicule.setTarifJournalier(95.0);
        vehicule.setAgence(agence);

        VehiculeDto vehiculeDto = vehiculeMapper.toDto(vehicule);
        assertEquals(1L, vehiculeDto.getAgenceId());
        assertEquals("123TU4567", vehiculeDto.getImmatriculation());
    }

    @Test
    void vehiculeValidationFailsOnCreateAndUpdateAndReturnsClientMessages() throws Exception {
        String invalidPayload = """
                {
                  "immatriculation": "",
                  "marque": "",
                  "modele": "",
                  "categorie": "",
                  "statut": "",
                  "tarifJournalier": -10
                }
                """;

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.validationErrors.immatriculation").exists())
                .andExpect(jsonPath("$.validationErrors.tarifJournalier").exists());

        mockMvc.perform(put("/vehicules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.immatriculation").exists());
    }

    @Test
    void vehiculeEndpointsWorkWithValidDtos() throws Exception {
        Vehicule saved = new Vehicule();
        saved.setIdVehicule(10L);
        saved.setImmatriculation("200TU1000");
        saved.setMarque("Peugeot");
        saved.setModele("208");
        saved.setCategorie("CITADINE");
        saved.setStatut("DISPONIBLE");
        saved.setTarifJournalier(110.0);

        when(vehiculeService.create(any(Vehicule.class))).thenReturn(saved);
        when(vehiculeService.findByImmatriculation("200TU1000")).thenReturn(saved);
        when(vehiculeService.findAllMarques()).thenReturn(List.of("Peugeot"));

        String validPayload = """
                {
                  "immatriculation": "200TU1000",
                  "marque": "Peugeot",
                  "modele": "208",
                  "categorie": "CITADINE",
                  "statut": "DISPONIBLE",
                  "tarifJournalier": 110.0
                }
                """;

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehicule").value(10))
                .andExpect(jsonPath("$.immatriculation").value("200TU1000"));

        mockMvc.perform(get("/vehicules/immatriculation").param("immatriculation", "200TU1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marque").value("Peugeot"));

        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Peugeot"));
    }

    @Test
    void agenceFindByNomHandlesUniqueNotFoundAndMultipleChoices() throws Exception {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Ariana");
        agence.setAdresse("1 Rue Hedi");
        agence.setTelephone("71585874");
        agence.setVille("Ariana");

        when(agenceService.findByNom("Ariana")).thenReturn(agence);
        when(agenceService.findByNom("Inconnue"))
                .thenThrow(new ResourceNotFoundException("Agence", "nom", "Inconnue"));
        when(agenceService.findByNom("Double"))
                .thenThrow(new MultipleChoicesException("Agence", "nom", "Double"));
        when(agenceService.findAgencesWithVehiculeCount())
                .thenReturn(List.of(new AgenceVehiculeCountDto(1L, "Ariana", "Ariana", 2L)));

        mockMvc.perform(get("/agences/nom").param("nom", "Ariana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Ariana"));

        mockMvc.perform(get("/agences/nom").param("nom", "Inconnue"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/agences/nom").param("nom", "Double"))
                .andExpect(status().isMultipleChoices())
                .andExpect(jsonPath("$.status").value(300));

        mockMvc.perform(get("/agences/vehicules-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreVehicules").value(2));
    }

    @Test
    void agenceEquipementAndContratValidationAndEndpoints() throws Exception {
        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"adresse\":\"\",\"telephone\":\"12\",\"ville\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.nom").exists())
                .andExpect(jsonPath("$.validationErrors.telephone").exists());

        mockMvc.perform(post("/equipements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.nom").exists());

        Equipement eqSaved = new Equipement();
        eqSaved.setIdEquipement(2L);
        eqSaved.setNom("GPS");
        when(equipementService.create(any(Equipement.class))).thenReturn(eqSaved);

        mockMvc.perform(post("/equipements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"GPS\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("GPS"));

        Contrat contrat = new Contrat();
        contrat.setIdContrat(7L);
        contrat.setDateSignature(LocalDate.of(2026, 5, 1));
        contrat.setMontantTotal(new BigDecimal("500.00"));
        contrat.setValide(true);
        when(contratService.findContratsAnneeEnCours()).thenReturn(List.of(contrat));
        when(contratService.update(eq(7L), any(Contrat.class))).thenReturn(contrat);

        mockMvc.perform(get("/contrats/annee-en-cours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idContrat").value(7));

        mockMvc.perform(put("/contrats/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dateSignature\":\"2026-05-01\",\"montantTotal\":500.00,\"valide\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").value(7));

        mockMvc.perform(post("/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montantTotal\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.dateSignature").exists())
                .andExpect(jsonPath("$.validationErrors.montantTotal").exists());
    }
}
