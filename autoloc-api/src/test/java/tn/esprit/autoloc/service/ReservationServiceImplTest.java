package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {
    @Mock IReservationRepository repository;
    @InjectMocks ReservationServiceImpl service;

    private Reservation valid() {
        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.of(2026, 4, 10));
        r.setDateFin(LocalDate.of(2026, 4, 15));
        return r;
    }

    @Test void checkValidAndInvalidDates() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, true));
        Reservation missing = valid(); missing.setDateFin(null);
        assertFalse(service.check(missing, false));
        Reservation reversed = valid(); reversed.setDateFin(reversed.getDateDebut().minusDays(1));
        assertFalse(service.check(reversed, false));
    }

    @Test void createAndCreationErrors() {
        Reservation r = valid();
        when(repository.save(r)).thenReturn(r);
        assertSame(r, service.create(r));
        Reservation withId = valid(); withId.setIdReservation(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(withId));
        Reservation invalid = valid(); invalid.setDateFin(invalid.getDateDebut().minusDays(2));
        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
    }

    @Test void findByIdAndFindAllNotFound() {
        Reservation r = valid(); r.setIdReservation(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(r));
        when(repository.findAll()).thenReturn(List.of(r));
        assertSame(r, service.findById(1L));
        assertEquals(List.of(r), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void updateRelationshipsAndDelete() {
        Reservation existing = valid(); existing.setIdReservation(1L);
        Vehicule vehicule = new Vehicule(); vehicule.setIdVehicule(2L);
        Client client = new Client(); client.setIdClient(3L);
        Contrat contrat = new Contrat(); contrat.setIdContrat(4L);
        Reservation changes = valid(); changes.setDateDebut(LocalDate.of(2026, 5, 1));
        changes.setDateFin(LocalDate.of(2026, 5, 7)); changes.setVehicule(vehicule); changes.setClient(client); changes.setContrat(contrat);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals(LocalDate.of(2026, 5, 1), existing.getDateDebut());
        assertSame(vehicule, existing.getVehicule());
        assertSame(client, existing.getClient());
        assertSame(contrat, existing.getContrat());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}
