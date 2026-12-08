package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.OffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private static final String ENTITY_NAME = "Vehicule";
    private static final ZoneId TIME_ZONE = ZoneId.of("Africa/Tunis");
    private static final DateTimeFormatter MATRICULE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyMMddHHmmssSSS");

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final Map<String, OffreStrategy> strategies;

    @Override
    protected JpaRepository<Vehicule, Long> getRepository() {
        return vehiculeRepository;
    }

    @Override
    protected String getEntityName() {
        return ENTITY_NAME;
    }

    @Override
    protected Long getId(Vehicule entity) {
        return entity != null ? entity.getIdVehicule() : null;
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setStatut(source.getStatut());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule entity, boolean isNew) {
        if (entity == null) return false;
        if (Utils.isNotEmpty(entity.getImmatriculation())) return false;
        if (Utils.isNotEmpty(entity.getMarque())) return false;
        if (entity.getTarifJournalier() == null || entity.getTarifJournalier() <= 0) return false;
        return true;
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre) {
        if (offre == null) {
            throw new IllegalArgumentException("L'offre ne peut pas être nulle.");
        }
        String beanName = resolveStrategyBeanName(offre);
        OffreStrategy strategy = strategies.get(beanName);
        if (strategy == null) {
            strategy = strategies.get(offre.name());
        }
        if (strategy == null) {
            throw new IllegalArgumentException("Offre inconnue : " + offre);
        }
        return strategy.calculer(vehicule.getTarifJournalier(), nbJours);
    }

    private String resolveStrategyBeanName(VehiculeOffre offre) {
        return switch (offre) {
            case STANDARD -> "standard";
            case WEEKEND -> "weekend";
            case LONGUE_DUREE -> "longueDuree";
        };
    }

    @Override
    public Vehicule desaffecterAgence(Long idVehicule) {
        Vehicule vehicule = findById(idVehicule);
        vehicule.setAgence(null);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule affecterAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(idAgence)));
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", String.valueOf(idEquipement)));
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        vehicule.getEquipements().add(equipement);
        return vehicule;
    }

    @Override
    public List<Vehicule> findByTarifJournalierGreaterThanEqual(Double tarifJournalier) {
        if (tarifJournalier == null || tarifJournalier < 0) {
            throw new IllegalArgumentException("Le tarif journalier doit être positif ou nul.");
        }
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarifJournalier);
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        if (immatriculation == null || immatriculation.trim().isEmpty()) {
            throw new IllegalArgumentException("L'immatriculation ne peut pas être vide.");
        }
        String trimmed = immatriculation.trim();
        return vehiculeRepository.findByImmatriculationJpql(trimmed)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, "immatriculation", trimmed));
    }

    @Override
    public List<Vehicule> findByAgenceEffectifGreaterThanEqual(int effectif) {
        if (effectif < 0) {
            throw new IllegalArgumentException("L'effectif minimum doit être positif ou nul.");
        }
        return vehiculeRepository.findByAgenceEffectifGreaterThanEqual(effectif);
    }

    @Override
    public List<String> findAllMarques() {
        return vehiculeRepository.findDistinctMarques();
    }

    @Override
    public List<Vehicule> findWithTarifAboveAverage() {
        return vehiculeRepository.findWithTarifAboveAverage();
    }

    @Override
    public Vehicule createDefaultVehicule() {
        String dateSuffix = LocalDateTime.now(TIME_ZONE).format(MATRICULE_DATE_FORMAT);
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("DEF-" + dateSuffix);
        vehicule.setMarque("DefaultMarque");
        vehicule.setModele("DefaultModele");
        vehicule.setCategorie("CITADINE");
        vehicule.setStatut("DISPONIBLE");
        vehicule.setTarifJournalier(100.0);
        return create(vehicule);
    }
}
