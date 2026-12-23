package ma.dentalsoft.clinique.service;

import ma.dentalsoft.clinique.dto.InterventionFacturable;

import java.util.List;

public interface InterventionsFacturables {
    List<InterventionFacturable> listerPourConsultationValidee(long consultationId);
}
