package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {
    @Mock IPaiementRepository repository;
    @InjectMocks PaiementServiceImpl service;

    @Test void checkAndReadOnlyCreation() {
        Paiement p = new Paiement(); p.setMontant(new BigDecimal("500"));
        assertTrue(service.check(p, true));
        assertFalse(service.check(null, false));
        assertFalse(service.check(new Paiement(), true));
        assertThrows(UnsupportedOperationException.class, () -> service.create(p));
        verify(repository, never()).save(any());
    }

    @Test void readOnlyUpdateAndSetFields() {
        Paiement p = new Paiement(); p.setMontant(new BigDecimal("500"));
        assertThrows(UnsupportedOperationException.class, () -> service.update(1L, p));
    }

    @Test void findByIdAndFindAll() {
        Paiement p = new Paiement(); p.setIdPaiement(1L); p.setMontant(new BigDecimal("500"));
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        when(repository.findAll()).thenReturn(List.of(p));
        assertSame(p, service.findById(1L));
        assertEquals(List.of(p), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void deleteUsesGenericDeletionRules() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
    }
}
