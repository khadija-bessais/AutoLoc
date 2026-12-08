package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {
    @Mock IContratRepository repository;
    @InjectMocks ContratServiceImpl service;

    private Contrat valid() {
        Contrat c = new Contrat();
        c.setDateSignature(LocalDate.of(2026, 1, 10));
        c.setMontantTotal(new BigDecimal("1500.00"));
        return c;
    }

    @Test void checkAndCreate() {
        assertTrue(service.check(valid(), true));
        assertFalse(service.check(null, true));
        Contrat invalid = valid(); invalid.setMontantTotal(null);
        assertFalse(service.check(invalid, false));
        Contrat c = valid();
        when(repository.save(c)).thenReturn(c);
        assertSame(c, service.create(c));
    }

    @Test void createRejectsIdAndInvalidData() {
        Contrat c = valid(); c.setIdContrat(1L);
        assertThrows(IllegalArgumentException.class, () -> service.create(c));
        Contrat invalid = valid(); invalid.setDateSignature(null);
        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
    }

    @Test void findByIdAndFindAll() {
        Contrat c = valid(); c.setIdContrat(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(repository.findAll()).thenReturn(List.of(c));
        assertSame(c, service.findById(1L));
        assertEquals(List.of(c), service.findAll());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test void updatePreservesRelationshipsAndDelete() {
        Contrat existing = valid(); existing.setIdContrat(1L);
        List<Paiement> paiements = List.of(new Paiement());
        Contrat changes = valid(); changes.setMontantTotal(new BigDecimal("2000"));
        changes.setValide(true); changes.setPaiements(paiements);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        assertSame(existing, service.update(1L, changes));
        assertEquals(new BigDecimal("2000"), existing.getMontantTotal());
        assertTrue(existing.isValide());
        assertSame(paiements, existing.getPaiements());
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test void findContratsAnneeEnCoursUsesCurrentYear() {
        int currentYear = LocalDate.now(ZoneId.of("Africa/Tunis")).getYear();
        Contrat c = valid(); c.setIdContrat(1L);
        when(repository.findByAnneeSignature(currentYear)).thenReturn(List.of(c));

        assertEquals(List.of(c), service.findContratsAnneeEnCours());
        verify(repository).findByAnneeSignature(currentYear);
    }
}
