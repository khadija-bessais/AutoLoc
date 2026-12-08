package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;
import java.util.Optional;

@Repository
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(Double tarifJournalier);

    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immatriculation")
    Optional<Vehicule> findByImmatriculationJpql(@Param("immatriculation") String immatriculation);

    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectif")
    List<Vehicule> findByAgenceEffectifGreaterThanEqual(@Param("effectif") int effectif);

    @Query("SELECT DISTINCT v.marque FROM Vehicule v WHERE v.marque IS NOT NULL")
    List<String> findDistinctMarques();

    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findWithTarifAboveAverage();
}
