package ma.dentalsoft.facture.config;

import ma.dentalsoft.facture.controller.FacturationController;
import ma.dentalsoft.facture.dao.ChargeDAO;
import ma.dentalsoft.facture.dao.FactureDAO;
import ma.dentalsoft.facture.dao.PaiementDAO;
import ma.dentalsoft.facture.service.ChargeService;
import ma.dentalsoft.facture.service.FactureService;
import ma.dentalsoft.facture.service.PaiementService;

public final class ApplicationContext {
    public FacturationController facturation(long auteurId) {
        FactureDAO factures = new FactureDAO();
        return new FacturationController(new FactureService(factures),
                new PaiementService(new PaiementDAO(), factures), new ChargeService(new ChargeDAO()), auteurId);
    }
}
