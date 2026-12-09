package tn.esprit.autoloc.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.service.IAgenceService;

@Component
public class AgenceScheduler {

    private final IAgenceService agenceService;

    public AgenceScheduler(IAgenceService agenceService) {
        this.agenceService = agenceService;
    }

    @Scheduled(fixedRate = 15000)
    public void genererRapportPeriodique() {
        agenceService.checkEffectifs();
    }
}