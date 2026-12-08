package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {
    @Mock IClientRepository repository;
    @InjectMocks ClientServiceImpl service;

    private Client valid() { Client c = new Client(); c.setNom("Ben Ali"); c.setPrenom("Nadia"); return c; }

    @Test void checkValidationAndCreate() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, true));
        Client invalid = valid(); invalid.setPrenom(" ");
        assertFalse(service.check(invalid, false));
        Client c = valid();
        when(repository.save(c)).thenReturn(c);
        assertSame(c, service.create(c));
    }

    @Test void createRejectsIdAndInvalidData() {
        Client withId = valid(); withId.setIdClient(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(withId));
        Client invalid = valid(); invalid.setNom("");
        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
        verify(repository, never()).save(any());
    }

    @Test void findByIdAndFindAll() {
        Client c = valid(); c.setIdClient(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(repository.findAll()).thenReturn(List.of(c));
        assertSame(c, service.findById(1L));
        assertEquals(List.of(c), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void updateAndDelete() {
        Client existing = valid(); existing.setIdClient(1L);
        Client changes = valid(); changes.setNom("Trabelsi");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals("Trabelsi", existing.getNom());
        assertEquals("Nadia", existing.getPrenom());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
    }
}
