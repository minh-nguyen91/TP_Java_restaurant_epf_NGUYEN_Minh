package fr.epf.restaurant.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.StatutCommandeFournisseur;

@Service
public class CommandeFournisseurService {

    private final CommandeFournisseurDao dao;
    private final StockService stockService;

    public CommandeFournisseurService(CommandeFournisseurDao dao, StockService stockService) {
        this.dao = dao;
        this.stockService = stockService;
    }

    @Transactional
    public Long creerCommande(CreerCommandeFournisseurRequest request) {
        CommandeFournisseur commande = new CommandeFournisseur();
        commande.setFournisseurId(request.getFournisseurId());
        commande.setStatut(StatutCommandeFournisseur.EN_ATTENTE);

        Long commandeId = dao.save(commande);

        for (CreerCommandeFournisseurRequest.LigneFournisseurRequest ligne : request.getLignes()) {
            dao.addLigneCommande(
                commandeId,
                ligne.getIngredientId(),
                ligne.getQuantite(),
                ligne.getPrixUnitaire()
            );
        }
        return commandeId;
    }

    @Transactional
    public void recevoirCommande(Long commandeId) {
        dao.updateStatut(commandeId, StatutCommandeFournisseur.RECUE);
        List<Map<String, Object>> lignes = dao.findLignesByCommandeId(commandeId);

        for (Map<String, Object> ligne : lignes) {
            Long ingredientId = ((Number) ligne.get("ingredientId")).longValue();
            Integer quantite = ((Number) ligne.get("quantiteCommandee")).intValue();

            stockService.modifierStock(ingredientId, quantite);
        }
    }
}