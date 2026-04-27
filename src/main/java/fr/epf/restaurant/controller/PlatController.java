package fr.epf.restaurant.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.model.Plat;

@RestController
@RequestMapping("/api/plats")
@CrossOrigin("*")
public class PlatController {

    private final PlatDao platDao;
    private final IngredientDao ingredientDao;

    public PlatController(PlatDao platDao, IngredientDao ingredientDao) {
        this.platDao = platDao;
        this.ingredientDao = ingredientDao;
    }

    @GetMapping
    public List<Plat> getPlats() {
        return platDao.findAll();
    }

    @PostMapping
    public void createPlat(@RequestBody Plat plat) {
        platDao.save(plat);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Plat> getPlatById(@PathVariable Long id) {
        return platDao.findById(id).map(plat -> {

            List<Map<String, Object>> recetteBrute = platDao.findRecetteByPlatId(id);

            List<Map<String, Object>> recetteEnrichie = new ArrayList<>();

            for (Map<String, Object> ligne : recetteBrute) {
                Long ingredientId = ((Number) ligne.get("ingredientId")).longValue();

                Map<String, Object> ligneFormattee = new HashMap<>();
                ligneFormattee.put("ingredient", ingredientDao.findById(ingredientId).orElse(null));
                ligneFormattee.put("quantiteRequise", ligne.get("quantite"));
                recetteEnrichie.add(ligneFormattee);
            }

            plat.setIngredients(recetteEnrichie);

            return ResponseEntity.ok(plat);

        }).orElse(ResponseEntity.notFound().build());
    }
}