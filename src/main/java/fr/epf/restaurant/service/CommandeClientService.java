package fr.epf.restaurant.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.exception.EntityNotFoundException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.StatutCommandeClient;

@Service
public class CommandeClientService {

    private final CommandeClientDao commandeDao;
    private final PlatDao platDao;
    private final IngredientDao ingredientDao;
    private final StockService stockService;

    public CommandeClientService(CommandeClientDao commandeDao,
                                 PlatDao platDao,
                                 IngredientDao ingredientDao,
                                 StockService stockService) {
        this.commandeDao = commandeDao;
        this.platDao = platDao;
        this.ingredientDao = ingredientDao;
        this.stockService = stockService;
    }

    @Transactional
    public Long creerCommande(CreerCommandeClientRequest request) {
        CommandeClient commande = new CommandeClient();
        commande.setClientId(request.getClientId());
        commande.setStatut(StatutCommandeClient.EN_ATTENTE);

        Long idCommande = commandeDao.save(commande);

        for (var ligne : request.getLignes()) {
            commandeDao.addLigneCommande(idCommande, ligne.getPlatId(), ligne.getQuantite());
        }

        return idCommande;
    }

    public List<CommandeClient> listerTout(String statut) {
        if (statut == null || statut.isBlank()) {
            return commandeDao.findAll();
        } else {
            StatutCommandeClient statutEnum = StatutCommandeClient.valueOf(statut);
            return commandeDao.findByStatut(statutEnum);
        }
    }

    @Transactional
    public PreparationResultDto preparerCommande(Long commandeId) {
        CommandeClient commande = commandeDao.findById(commandeId)
                .orElseThrow(() -> new EntityNotFoundException(
                    "Commande " + commandeId + " introuvable."));

        if (commande.getStatut() != StatutCommandeClient.EN_ATTENTE) {
            throw new IllegalStateException("La commande doit être EN_ATTENTE pour être préparée.");
        }

        Map<Long, Integer> besoinsIngredients = new HashMap<>();
        List<Map<String, Object>> lignesCommande = commandeDao.findLignesByCommandeId(commandeId);

        for (Map<String, Object> ligne : lignesCommande) {
            Long platId = ((Number) ligne.get("platId")).longValue();

            Integer quantitePlat = ((Number) ligne.get("quantite")).intValue();

            List<Map<String, Object>> recette = platDao.findRecetteByPlatId(platId);

            for (Map<String, Object> ingredient : recette) {
                Long ingredientId = ((Number) ingredient.get("ingredientId")).longValue();

                Integer quantiteRequisePourUnPlat = ((Number) ingredient.get("quantite")).intValue();

                int quantiteTotale = quantitePlat * quantiteRequisePourUnPlat;
                besoinsIngredients.merge(ingredientId, quantiteTotale, Integer::sum);
            }
        }

        for (Map.Entry<Long, Integer> besoin : besoinsIngredients.entrySet()) {
            Long ingredientId = besoin.getKey();
            Integer quantiteRequise = besoin.getValue();

            Ingredient ing = ingredientDao.findById(ingredientId)
                    .orElseThrow(() -> new EntityNotFoundException("Ingrédient introuvable."));

            if (ing.getStockActuel() < quantiteRequise) {
                throw new StockInsuffisantException("Stock insuffisant pour l'ingrédient : " + ing.getNom());
            }
        }

        for (Map.Entry<Long, Integer> besoin : besoinsIngredients.entrySet()) {
            stockService.modifierStock(besoin.getKey(), -besoin.getValue());
        }

        commandeDao.updateStatut(commandeId, StatutCommandeClient.EN_PREPARATION);
        commande.setStatut(StatutCommandeClient.EN_PREPARATION);

        PreparationResultDto resultat = new PreparationResultDto();
        resultat.setCommande(commande);
        resultat.setAlertes(stockService.verifierAlertes());

        return resultat;
    }
}