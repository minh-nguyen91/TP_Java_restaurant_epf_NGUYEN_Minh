package fr.epf.restaurant.service;

import java.util.ArrayList;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.exception.EntityNotFoundException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.StatutCommandeClient;

public class CommandeClientServiceTest {

    private CommandeClientService service;
    private CommandeClientDao commandeDao;
    private JdbcTemplate jdbc;

    @BeforeEach
    public void setUp() {
        DataSource ds = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:schema.sql")
                .build();
        jdbc = new JdbcTemplate(ds);

        IngredientDao ingredientDao = new IngredientDao(jdbc);
        PlatDao platDao = new PlatDao(jdbc);
        commandeDao = new CommandeClientDao(jdbc);
        StockService stockService = new StockService(ingredientDao);

        service = new CommandeClientService(commandeDao, platDao, ingredientDao, stockService);

        jdbc.update("INSERT INTO CLIENT (id, nom, prenom, email) VALUES (1, 'Margot', 'Table', 'm@epf.fr')");
        jdbc.update("INSERT INTO INGREDIENT (id, nom, unite, stock_actuel, seuil_alerte) VALUES (10, 'Farine', 'kg', 5.0, 10.0)");
        jdbc.update("INSERT INTO PLAT (id, nom, prix, description) VALUES (100, 'Pasta', 15.0, 'Miam')");
        jdbc.update("INSERT INTO PLAT_INGREDIENT (plat_id, ingredient_id, quantite_requise) VALUES (100, 10, 2.0)");
    }

    @Test
    public void testCreerCommandeClientInexistantDoitLancerException() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(999L);
        req.setLignes(new ArrayList<>());

        Throwable e = assertThrows(DataIntegrityViolationException.class, () -> service.creerCommande(req));
        assertNotNull(e.getMessage());
    }

    @Test
    public void testPreparerCommandeStockInsuffisantDoitLancerException() {
        CommandeClient cmd = new CommandeClient();
        cmd.setClientId(1L);
        cmd.setStatut(StatutCommandeClient.EN_ATTENTE);
        Long id = commandeDao.save(cmd);
        commandeDao.addLigneCommande(id, 100L, 10);

        Throwable e = assertThrows(StockInsuffisantException.class, () -> service.preparerCommande(id));
        assertNotNull(e.getMessage());
    }

    @Test
    public void testPreparerCommandeDoitChangerLeStatutEnPreparation() {
        CommandeClient cmd = new CommandeClient();
        cmd.setClientId(1L);
        cmd.setStatut(StatutCommandeClient.EN_ATTENTE);
        Long id = commandeDao.save(cmd);
        commandeDao.addLigneCommande(id, 100L, 1);

        service.preparerCommande(id);

        CommandeClient result = commandeDao.findById(id).orElseThrow();
        assertEquals(StatutCommandeClient.EN_PREPARATION, result.getStatut());
    }

    @Test
    public void testPreparerCommandeInexistanteDoitLancerException() {
        Throwable e = assertThrows(EntityNotFoundException.class, () -> service.preparerCommande(888L));
        assertNotNull(e.getMessage());
    }

    @Test
    public void testPreparerCommandeDoitReduireLeStock() {
        CommandeClient cmd = new CommandeClient();
        cmd.setClientId(1L);
        cmd.setStatut(StatutCommandeClient.EN_ATTENTE);
        Long id = commandeDao.save(cmd);
        commandeDao.addLigneCommande(id, 100L, 1);

        service.preparerCommande(id);

        Double stock = jdbc.queryForObject("SELECT stock_actuel FROM INGREDIENT WHERE id = 10", Double.class);
        assertEquals(3.0, stock);
    }
}