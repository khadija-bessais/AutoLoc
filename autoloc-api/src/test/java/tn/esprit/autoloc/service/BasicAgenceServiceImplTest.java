package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {
    @Mock IAgenceRepository repository;
    @InjectMocks BasicAgenceServiceImpl service;

    private Agence validAgence() {
        Agence agence = new Agence();
        agence.setNom("Tunis"); agence.setAdresse("Centre"); agence.setTelephone("71111222"); agence.setVille("Tunis");
        return agence;
    }

    @Test void check_validAndInvalid() {
        assertTrue(service.check(validAgence(), true));
        assertFalse(service.check(null, true));
        Agence invalid = validAgence(); invalid.setAdresse(" ");
        assertFalse(service.check(invalid, false));
    }

    @Test void create_success() {
        Agence agence = validAgence();
        when(repository.save(agence)).thenReturn(agence);
        assertSame(agence, service.create(agence));
        verify(repository).save(agence);
    }

    @Test void create_rejectsIdAndInvalidData() {
        Agence withId = validAgence(); withId.setIdAgence(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(withId));
        Agence invalid = validAgence(); invalid.setNom("");
        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
        verify(repository, never()).save(any());
    }

    @Test void findById_findAll_update_delete() {
        Agence existing = validAgence(); existing.setIdAgence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.findAll()).thenReturn(List.of(existing));
        assertSame(existing, service.findById(1L));
        assertEquals(List.of(existing), service.findAll());
        when(repository.save(existing)).thenReturn(existing);
        Agence changes = validAgence(); changes.setNom("Ariana");
        assertSame(existing, service.update(1L, changes));
        assertEquals("Ariana", existing.getNom());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test void findUpdateDeleteAndHasVehiculesHandleMissingEntities() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        Agence agence = validAgence();

        assertThrows(ResourceNotFoundException.class,
                () -> service.update(99L, agence));        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));

        agence.setIdAgence(1L); agence.setVehicules(List.of(new Vehicule()));
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        assertTrue(service.hasVehicules(1L));
    }
}
