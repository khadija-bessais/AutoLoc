package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.OffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {
    @Mock IVehiculeRepository vehiculeRepository;
    @Mock IAgenceRepository agenceRepository;
    @Mock IEquipementRepository equipementRepository;
    @Mock OffreStrategy strategy;
    @InjectMocks VehiculeServiceImpl service;

    private Vehicule valid() {
        Vehicule v = new Vehicule();
        v.setImmatriculation("1000TU"); v.setMarque("Toyota"); v.setTarifJournalier(80.0);
        return v;
    }

    @Test void checkAndCreate() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, true));
        Vehicule invalid = valid(); invalid.setTarifJournalier(0.0);
        assertFalse(service.check(invalid, false));
        Vehicule v = valid();
        when(vehiculeRepository.save(v)).thenReturn(v);
        assertSame(v, service.create(v));
    }

    @Test void createRejectsIdAndInvalidData() {
        Vehicule v = valid(); v.setIdVehicule(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(v));
        Vehicule invalid = valid(); invalid.setImmatriculation("");
        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
    }

    @Test void findByIdFindAllAndUpdate() {
        Vehicule existing = valid(); existing.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vehiculeRepository.findAll()).thenReturn(List.of(existing));
        assertSame(existing, service.findById(1L));
        assertEquals(List.of(existing), service.findAll());
        Vehicule changes = valid(); changes.setMarque("Renault"); changes.setTarifJournalier(100.0);
        when(vehiculeRepository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals("Renault", existing.getMarque());
        assertEquals(100.0, existing.getTarifJournalier());
        when(vehiculeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void deleteSuccessAndNotFound() {
        when(vehiculeRepository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(vehiculeRepository).deleteById(1L);
        when(vehiculeRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
    }

    @Test void affecterAndDesaffecterAgence() {
        Vehicule v = valid(); v.setIdVehicule(1L);
        Agence agence = new Agence(); agence.setIdAgence(2L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(vehiculeRepository.save(v)).thenReturn(v);
        assertSame(v, service.affecterAgence(1L, 2L));
        assertSame(agence, v.getAgence());
        assertSame(v, service.desaffecterAgence(1L));
        assertNull(v.getAgence());
    }

    @Test void affecterAgenceNotFound() {
        Vehicule v = valid(); v.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.affecterAgence(1L, 99L));
    }

    @Test void affecterEquipementInitializesAndAdds() {
        Vehicule v = valid(); v.setIdVehicule(1L); v.setEquipements(null);
        Equipement equipement = new Equipement(); equipement.setIdEquipement(3L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(equipement));
        assertSame(v, service.affecterEquipement(1L, 3L));
        assertEquals(List.of(equipement), v.getEquipements());
    }

    @Test void affecterEquipementNotFound() {
        Vehicule v = valid(); v.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.affecterEquipement(1L, 99L));
    }

    @Test void calculTarifUsesConfiguredStrategy() throws Exception {
        java.lang.reflect.Field field = VehiculeServiceImpl.class.getDeclaredField("strategies");
        field.setAccessible(true);
        field.set(service, Map.of("standard", strategy, "weekend", strategy, "longueDuree", strategy));
        Vehicule v = valid();
        when(strategy.calculer(80.0, 5)).thenReturn(400.0);
        assertEquals(400.0, service.calculTarif(v, 5, VehiculeOffre.STANDARD));
        assertEquals(400.0, service.calculTarif(v, 5, VehiculeOffre.WEEKEND));
        assertEquals(400.0, service.calculTarif(v, 5, VehiculeOffre.LONGUE_DUREE));
        assertThrows(IllegalArgumentException.class, () -> service.calculTarif(v, 5, null));
        verify(strategy, times(3)).calculer(80.0, 5);
    }

    @Test void keywordsAndJpqlQueriesDelegateProperly() {
        Vehicule v1 = valid(); v1.setIdVehicule(1L);
        when(vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(50.0))
                .thenReturn(List.of(v1));
        assertEquals(List.of(v1), service.findByTarifJournalierGreaterThanEqual(50.0));
        assertThrows(IllegalArgumentException.class, () -> service.findByTarifJournalierGreaterThanEqual(-1.0));

        when(vehiculeRepository.findByImmatriculationJpql("1000TU")).thenReturn(Optional.of(v1));
        assertSame(v1, service.findByImmatriculation(" 1000TU "));
        when(vehiculeRepository.findByImmatriculationJpql("MISSING")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByImmatriculation("MISSING"));
        assertThrows(IllegalArgumentException.class, () -> service.findByImmatriculation(" "));

        when(vehiculeRepository.findByAgenceEffectifGreaterThanEqual(5)).thenReturn(List.of(v1));
        assertEquals(List.of(v1), service.findByAgenceEffectifGreaterThanEqual(5));
        assertThrows(IllegalArgumentException.class, () -> service.findByAgenceEffectifGreaterThanEqual(-1));

        when(vehiculeRepository.findDistinctMarques()).thenReturn(List.of("Toyota", "Renault"));
        assertEquals(List.of("Toyota", "Renault"), service.findAllMarques());

        when(vehiculeRepository.findWithTarifAboveAverage()).thenReturn(List.of(v1));
        assertEquals(List.of(v1), service.findWithTarifAboveAverage());
    }

    @Test void createDefaultVehiculeGeneratesDateImmatriculation() {
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));
        Vehicule created = service.createDefaultVehicule();
        assertNotNull(created.getImmatriculation());
        assertTrue(created.getImmatriculation().startsWith("DEF-"));
        assertTrue(created.getImmatriculation().length() <= 20);
        assertEquals("DefaultMarque", created.getMarque());
        assertEquals(100.0, created.getTarifJournalier());
        verify(vehiculeRepository).save(any(Vehicule.class));
    }
}
