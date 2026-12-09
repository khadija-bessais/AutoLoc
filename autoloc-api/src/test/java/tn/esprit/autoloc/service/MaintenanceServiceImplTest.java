package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceImplTest {
    @Mock IMaintenanceRepository repository;
    @InjectMocks MaintenanceServiceImpl service;

    private Maintenance valid() {
        Maintenance m = new Maintenance();
        m.setDescription("Vidange"); m.setCout(120.0); m.setDateMaintenance(LocalDate.of(2026, 3, 1));
        return m;
    }

    @Test void checkValidAndInvalid() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, true));
        Maintenance invalid = valid(); invalid.setCout(-1.0);
        assertFalse(service.check(invalid, false));
        invalid.setCout(10.0); invalid.setDescription("");
        assertFalse(service.check(invalid, false));
    }

    @Test void createAndCreationErrors() {
        Maintenance m = valid();
        when(repository.save(m)).thenReturn(m);
        assertSame(m, service.create(m));
        Maintenance withId = valid(); withId.setIdMaintenance(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(withId));
        Maintenance maintenance = validMaintenanceWithNegativeCost();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.create(maintenance)
        );    }

    private Maintenance validMaintenanceWithNegativeCost() { Maintenance m = valid(); m.setCout(-5.0); return m; }

    @Test void findByIdAndFindAllNotFound() {
        Maintenance m = valid(); m.setIdMaintenance(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(m));
        when(repository.findAll()).thenReturn(List.of(m));
        assertSame(m, service.findById(1L));
        assertEquals(List.of(m), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void updateVehicleRelationshipAndDelete() {
        Maintenance existing = valid(); existing.setIdMaintenance(1L);
        Vehicule vehicule = new Vehicule(); vehicule.setIdVehicule(7L);
        Maintenance changes = valid(); changes.setDescription("Freins"); changes.setCout(250.0); changes.setVehicule(vehicule);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals("Freins", existing.getDescription());
        assertEquals(250.0, existing.getCout());
        assertSame(vehicule, existing.getVehicule());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}
