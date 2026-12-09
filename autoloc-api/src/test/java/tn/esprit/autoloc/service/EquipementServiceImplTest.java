package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipementServiceImplTest {
    @Mock IEquipementRepository repository;
    @InjectMocks EquipementServiceImpl service;

    private Equipement valid() { Equipement e = new Equipement(); e.setNom("GPS"); return e; }

    @Test void checkAndCreate() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, true));
        Equipement invalid = valid(); invalid.setNom(" ");
        assertFalse(service.check(invalid, false));
        Equipement e = valid();
        when(repository.save(e)).thenReturn(e);
        assertSame(e, service.create(e));
    }

    @Test void createRejectsIdAndInvalidData() {
        Equipement e = valid(); e.setIdEquipement(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        Equipement equipement = new Equipement();

        assertThrows(IllegalArgumentException.class,
                () -> service.create(equipement));    }

    @Test void findByIdAndFindAllNotFound() {
        Equipement e = valid(); e.setIdEquipement(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(e));
        when(repository.findAll()).thenReturn(List.of(e));
        assertSame(e, service.findById(1L));
        assertEquals(List.of(e), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void updateVehicleRelationshipAndDelete() {
        Equipement existing = valid(); existing.setIdEquipement(1L);
        List<Vehicule> vehicules = List.of(new Vehicule());
        Equipement changes = valid(); changes.setNom("Camera"); changes.setVehicules(vehicules);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals("Camera", existing.getNom());
        assertSame(vehicules, existing.getVehicules());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}
