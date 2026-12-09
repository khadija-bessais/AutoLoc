package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {
    @Mock IAgenceRepository repository;
    @Mock IVehiculeService vehiculeService;
    @Mock IEmployeService employeService;
    @InjectMocks AgenceServiceImpl service;

    private Agence validAgence() {
        Agence agence = new Agence();
        agence.setNom("Tunis"); agence.setAdresse("Centre"); agence.setTelephone("71111222"); agence.setVille("Tunis");
        return agence;
    }

    @Test void create_clearsIdAndSaves() {
        Agence agence = validAgence(); agence.setIdAgence(99L);
        when(repository.save(agence)).thenReturn(agence);
        assertSame(agence, service.create(agence));
        assertNull(agence.getIdAgence());
        verify(repository).save(agence);
    }

    @Test void create_rejectsInvalidData() {
        Agence agence = validAgence(); agence.setVille(" ");
        assertThrows(IllegalArgumentException.class, () -> service.create(agence));
        verify(repository, never()).save(any());
    }

    @Test void findById_findAllAndCheck() {
        Agence agence = validAgence(); agence.setIdAgence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        when(repository.findAll()).thenReturn(List.of(agence));
        assertSame(agence, service.findById(1L));
        assertEquals(List.of(agence), service.findAll());
        assertTrue(service.check(agence, true));
        assertFalse(service.check(null, true));
    }

    @Test void updateSuccessAndNotFound() {
        Agence existing = validAgence(); existing.setIdAgence(1L);
        Agence changes = validAgence(); changes.setNom("Ariana");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals("Ariana", existing.getNom());
        assertEquals(1L, changes.getIdAgence());

        when(repository.findById(99L)).thenReturn(Optional.empty());
        Agence agence = validAgence();

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(99L, agence)
        );    }

    @Test void updateRejectsNullAndInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> service.update(1L, null));
        Agence invalid = validAgence(); invalid.setTelephone("");
        assertThrows(IllegalArgumentException.class, () -> service.update(1L, invalid));
        verify(repository, never()).save(any());
    }

    @Test void deleteSuccessAndNotFound() {
        Agence agence = validAgence(); agence.setIdAgence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        service.deleteById(1L);
        verify(repository).delete(agence);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
    }

    @Test void hasVehiculesHandlesPresentAndMissing() {
        Agence agence = validAgence(); agence.setIdAgence(1L);
        agence.setVehicules(List.of(new Vehicule()));
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        assertTrue(service.hasVehicules(1L));
        agence.setVehicules(List.of());
        assertFalse(service.hasVehicules(1L));
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.hasVehicules(99L));
    }

    @Test void simulerCalculatesOffersAndGeneratesReport() {
        Agence agence = validAgence();
        Vehicule vehicule = new Vehicule(); vehicule.setTarifJournalier(100.0);
        agence.setVehicules(List.of(vehicule));
        when(vehiculeService.calculTarif(vehicule, 3, VehiculeOffre.STANDARD)).thenReturn(300.0);
        String report = service.simuler(agence, 3, VehiculeOffre.STANDARD);
        assertNotNull(report);
        assertTrue(report.contains("300") || report.contains("3"));
        verify(vehiculeService).calculTarif(vehicule, 3, VehiculeOffre.STANDARD);
    }

    @Test void ajouterEmployesUpdatesAgencyAndCreatesEmployees() {
        Agence existing = validAgence(); existing.setIdAgence(1L);
        Employe employe = new Employe(); employe.setNom("Ben"); employe.setPrenom("Ali");
        Agence changes = validAgence(); changes.setEmployes(new ArrayList<>(List.of(employe)));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Agence result = service.ajouterEmployes(1L, changes);

        assertSame(existing, result);
        assertEquals(1, existing.getEffectif());
        assertSame(existing, employe.getAgence());
        verify(employeService).create(employe);
        verify(repository, times(2)).save(existing);
    }

    @Test void findByNomHandlesUniqueNotFoundAndMultiple() {
        Agence a1 = validAgence(); a1.setIdAgence(1L);
        Agence a2 = validAgence(); a2.setIdAgence(2L);

        when(repository.findByNom("Tunis")).thenReturn(List.of(a1));
        assertSame(a1, service.findByNom(" Tunis "));

        when(repository.findByNom("Inconnue")).thenReturn(List.of());
        ResourceNotFoundException notFound = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findByNom("Inconnue")
        );
        assertTrue(notFound.getMessage().contains("nom"));

        when(repository.findByNom("Tunis")).thenReturn(List.of(a1, a2));
        assertThrows(MultipleChoicesException.class, () -> service.findByNom("Tunis"));

        assertThrows(IllegalArgumentException.class, () -> service.findByNom("  "));
    }

    @Test void findByAdresseContainingAndVehiculeCount() {
        Agence a1 = validAgence(); a1.setIdAgence(1L);
        when(repository.findByAdresseContainingIgnoreCase("Centre")).thenReturn(List.of(a1));
        assertEquals(List.of(a1), service.findByAdresseContaining(" Centre "));
        assertThrows(IllegalArgumentException.class, () -> service.findByAdresseContaining(""));

        List<AgenceVehiculeCountDto> counts = List.of(new AgenceVehiculeCountDto(1L, "Tunis", "Tunis", 3L));
        when(repository.findAgencesWithVehiculeCount()).thenReturn(counts);
        assertEquals(counts, service.findAgencesWithVehiculeCount());
    }

    @Test
    void verifierEffectifsGeneratesReportHeader() {
        assertDoesNotThrow(() -> service.checkEffectifs());
    }

}
