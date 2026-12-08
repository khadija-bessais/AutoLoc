package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre);

    Vehicule desaffecterAgence(Long idVehicule);

    Vehicule affecterAgence(Long idVehicule, Long idAgence);

    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    List<Vehicule> findByTarifJournalierGreaterThanEqual(Double tarifJournalier);

    Vehicule findByImmatriculation(String immatriculation);

    List<Vehicule> findByAgenceEffectifGreaterThanEqual(int effectif);

    List<String> findAllMarques();

    List<Vehicule> findWithTarifAboveAverage();

    Vehicule createDefaultVehicule();
}
