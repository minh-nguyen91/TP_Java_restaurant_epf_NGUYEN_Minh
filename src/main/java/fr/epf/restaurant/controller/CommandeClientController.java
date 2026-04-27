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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.ClientDao;
import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.StatutCommandeClient;
import fr.epf.restaurant.service.CommandeClientService;

@RestController
@RequestMapping("/api/commandes/client")
@CrossOrigin("*")
public class CommandeClientController {

    private final CommandeClientService commandeService;
    private final CommandeClientDao commandeDao;
    private final ClientDao clientDao;
    private final PlatDao platDao;

    public CommandeClientController(CommandeClientService commandeService,
                                    CommandeClientDao commandeDao,
                                    ClientDao clientDao,
                                    PlatDao platDao) {
        this.commandeService = commandeService;
        this.commandeDao = commandeDao;
        this.clientDao = clientDao;
        this.platDao = platDao;
    }

    private CommandeClient enrichir(CommandeClient c) {
        c.setClient(clientDao.findById(c.getClientId()).orElse(null));

        List<Map<String, Object>> lignesBrutes = commandeDao.findLignesByCommandeId(c.getId());
        List<Map<String, Object>> lignesEnrichies = new ArrayList<>();

        for (Map<String, Object> ligne : lignesBrutes) {
            Map<String, Object> ligneFormattee = new LinkedHashMap<>();
            Long platId = ((Number) ligne.get("platId")).longValue();

            ligneFormattee.put("id", platId);
            ligneFormattee.put("plat", platDao.findById(platId).orElse(null));
            ligneFormattee.put("quantite", ligne.get("quantite"));

            lignesEnrichies.add(ligneFormattee);
        }

        c.setLignes(lignesEnrichies);
        return c;
    }

    @GetMapping
    public List<CommandeClient> getCommandes(@RequestParam(required = false) String statut) {
        return commandeService.listerTout(statut).stream().map(this::enrichir).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommandeClient> getCommandeById(@PathVariable Long id) {
        return commandeDao.findById(id).map(c -> ResponseEntity.ok(enrichir(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CommandeClient> creerCommande(@RequestBody CreerCommandeClientRequest request) {
        Long id = commandeService.creerCommande(request);
        CommandeClient nouvelleCommande = commandeDao.findById(id).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(enrichir(nouvelleCommande));
    }

    @PutMapping("/{id}/preparer")
    public PreparationResultDto preparerCommande(@PathVariable Long id) {
        PreparationResultDto result = commandeService.preparerCommande(id);
        result.setCommande(enrichir(result.getCommande()));
        return result;
    }

    @PutMapping("/{id}/servir")
    public void servirCommande(@PathVariable Long id) {
        commandeDao.updateStatut(id, StatutCommandeClient.SERVIE);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCommande(@PathVariable Long id) {
        commandeDao.delete(id);
    }
}