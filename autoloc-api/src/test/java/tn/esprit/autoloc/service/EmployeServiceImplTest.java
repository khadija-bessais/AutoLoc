package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {
    @Mock IEmployeRepository repository;
    @InjectMocks EmployeServiceImpl service;

    private Employe valid() { Employe e = new Employe(); e.setNom("Jebali"); e.setPrenom("Sami"); return e; }

    @Test void checkAndCreate() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, false));
        Employe invalid = valid(); invalid.setNom("");
        assertFalse(service.check(invalid, true));
        Employe e = valid();
        when(repository.save(e)).thenReturn(e);
        assertSame(e, service.create(e));
    }

    @Test void createRejectsIdAndInvalidData() {
        Employe e = valid(); e.setIdEmploye(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        Employe invalid = valid(); invalid.setPrenom(" ");
        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
    }

    @Test void findByIdAndFindAllNotFound() {
        Employe e = valid(); e.setIdEmploye(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(e));
        when(repository.findAll()).thenReturn(List.of(e));
        assertSame(e, service.findById(1L));
        assertEquals(List.of(e), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void updateAgencyRelationshipAndDelete() {
        Employe existing = valid(); existing.setIdEmploye(1L);
        Agence agence = new Agence(); agence.setIdAgence(5L);
        Employe changes = valid(); changes.setNom("Dridi"); changes.setAgence(agence);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals("Dridi", existing.getNom());
        assertSame(agence, existing.getAgence());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}
