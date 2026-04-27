package fr.epf.restaurant.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.AlerteStockDto;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.service.StockService;

@RestController
@RequestMapping("/api/ingredients")
@CrossOrigin("*")
public class IngredientController {

    private final IngredientDao ingredientDao;
    private final StockService stockService;

    public IngredientController(IngredientDao ingredientDao, StockService stockService) {
        this.ingredientDao = ingredientDao;
        this.stockService = stockService;
    }

    @GetMapping
    public List<Ingredient> getIngredients() {
        return ingredientDao.findAll();
    }

    @GetMapping("/alertes")
    public List<AlerteStockDto> getAlertes() {
        return stockService.verifierAlertes();
    }

    @GetMapping("/{id}/prix")
    public List<Map<String, Object>> getPrixParFournisseur(@PathVariable Long id) {
        return ingredientDao.findFournisseursEtPrix(id);
    }

    @GetMapping("/{id}/recommandation")
    public fr.epf.restaurant.dto.RecommandationDto getRecommandation(@PathVariable Long id) {
        return stockService.getRecommandation(id);
    }
}