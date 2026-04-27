package fr.epf.restaurant.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.AlerteStockDto;
import fr.epf.restaurant.dto.RecommandationDto;
import fr.epf.restaurant.exception.EntityNotFoundException;
import fr.epf.restaurant.model.Ingredient;

@Service
public class StockService {

    private final IngredientDao ingredientDao;

    public StockService(IngredientDao ingredientDao) {
        this.ingredientDao = ingredientDao;
    }

    public void modifierStock(Long ingredientId, int quantite) {
        ingredientDao.updateStock(ingredientId, quantite);
    }

    public List<AlerteStockDto> verifierAlertes() {
        List<Ingredient> ingredientsEnAlerte = ingredientDao.findIngredientsSousAlerte();

        List<AlerteStockDto> alertes = new ArrayList<>();

        for (Ingredient ing : ingredientsEnAlerte) {
            int quantiteACommander = 2 * (ing.getSeuilAlerte() - ing.getStockActuel());

            AlerteStockDto dto = new AlerteStockDto(
                    ing.getNom(),
                    ing.getStockActuel(),
                    ing.getSeuilAlerte(),
                    quantiteACommander
            );

            alertes.add(dto);
        }

        return alertes;
    }

    public RecommandationDto getRecommandation(Long ingredientId) {
        Ingredient ingredient = ingredientDao.findById(ingredientId)
                .orElseThrow(() -> new EntityNotFoundException("Ingrédient introuvable"));

        List<Map<String, Object>> fournisseurs = ingredientDao.findFournisseursEtPrix(ingredientId);

        if (fournisseurs.isEmpty()) {
            throw new IllegalStateException("Aucun fournisseur pour l'ingrédient " + ingredient.getNom());
        }

        Map<String, Object> fournisseurMoinsCher = fournisseurs.stream()
                .min(Comparator.comparingDouble(f -> ((Number) f.get("prixUnitaire")).doubleValue()))
                .orElseThrow();

        int quantiteRecommandee;
        if (ingredient.getStockActuel() < ingredient.getSeuilAlerte()) {
            quantiteRecommandee = (int) (2 * (ingredient.getSeuilAlerte() - ingredient.getStockActuel()));
        } else {
            quantiteRecommandee = (int) Math.round(ingredient.getSeuilAlerte());
        }
        return new RecommandationDto(
                        ((Number) fournisseurMoinsCher.get("fournisseurId")).longValue(),
                        (String) fournisseurMoinsCher.get("fournisseurNom"),
                        ((Number) fournisseurMoinsCher.get("prixUnitaire")).doubleValue(),
                        quantiteRecommandee
        );
    }
}