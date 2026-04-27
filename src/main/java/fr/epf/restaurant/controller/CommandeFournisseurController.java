package fr.epf.restaurant.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.StatutCommandeFournisseur;
import fr.epf.restaurant.service.CommandeFournisseurService;

@RestController
@RequestMapping("/api/commandes/fournisseur")
@CrossOrigin("*")
public class CommandeFournisseurController {

    private final CommandeFournisseurDao commandeDao;
    private final CommandeFournisseurService commandeService;
    private final FournisseurDao fournisseurDao;
    private final IngredientDao ingredientDao;

    public CommandeFournisseurController(
        CommandeFournisseurDao commandeDao,
        CommandeFournisseurService commandeService,
        FournisseurDao fournisseurDao,
        IngredientDao ingredientDao) {
            this.commandeDao = commandeDao;
            this.commandeService = commandeService;
            this.fournisseurDao = fournisseurDao;
            this.ingredientDao = ingredientDao;
    }

    private CommandeFournisseur enrichir(CommandeFournisseur c) {
        c.setFournisseur(fournisseurDao.findById(c.getFournisseurId()).orElse(null));

        List<Map<String, Object>> lignesBrutes = commandeDao.findLignesByCommandeId(c.getId());
        List<Map<String, Object>> lignesEnrichies = new ArrayList<>();

        for (Map<String, Object> ligne : lignesBrutes) {
            Map<String, Object> ligneFormattee = new LinkedHashMap<>();

            Long ingredientId = ((Number) ligne.get("ingredientId")).longValue();

            ligneFormattee.put("id", ingredientId);
            ligneFormattee.put("ingredient", ingredientDao.findById(ingredientId).orElse(null));
            ligneFormattee.put("quantiteCommandee", ligne.get("quantiteCommandee"));
            ligneFormattee.put("prixUnitaire", ligne.get("prixUnitaire"));

            lignesEnrichies.add(ligneFormattee);
        }

        c.setLignes(lignesEnrichies);
        return c;
    }

    @GetMapping
    public List<CommandeFournisseur> getCommandes() {
        return commandeDao.findAll().stream().map(this::enrichir).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommandeFournisseur> getCommandeById(@PathVariable Long id) {
        return commandeDao.findById(id).map(c -> ResponseEntity.ok(enrichir(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CommandeFournisseur> creerCommande(@RequestBody CreerCommandeFournisseurRequest request) {
        Long id = commandeService.creerCommande(request);
        CommandeFournisseur nouvelleCommande = commandeDao.findById(id).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(enrichir(nouvelleCommande));
    }

    @PutMapping("/{id}/envoyer")
    public void envoyerCommande(@PathVariable Long id) {
        commandeDao.updateStatut(id, StatutCommandeFournisseur.ENVOYEE);
    }

    @PutMapping("/{id}/recevoir")
    public void recevoirCommande(@PathVariable Long id) {
        commandeService.recevoirCommande(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCommande(@PathVariable Long id) {
        commandeDao.delete(id);
    }
}