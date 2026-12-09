
package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDto;

import java.util.List;

@Repository
public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findByNom(String nom);

    List<Agence> findByAdresseContainingIgnoreCase(String adresse);

    @Query("SELECT new tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDto(a.idAgence, a.nom, a.ville, COUNT(v)) " +
            "FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom, a.ville")
    List<AgenceVehiculeCountDto> findAgencesWithVehiculeCount();

    interface AgenceEffectifProjection {
        Long getIdAgence();
        String getNom();
        Integer getEffectif();
        Long getNbEmployes();
    }

    @Query("SELECT a.idAgence AS idAgence, " +
            "a.nom AS nom, " +
            "a.effectif AS effectif, " +
            "COUNT(e.idEmploye) AS nbEmployes " +
            "FROM Agence a LEFT JOIN a.employes e " +
            "GROUP BY a.idAgence, a.nom, a.effectif")
    List<AgenceEffectifProjection> findAllWithEmployeeCount();
}
