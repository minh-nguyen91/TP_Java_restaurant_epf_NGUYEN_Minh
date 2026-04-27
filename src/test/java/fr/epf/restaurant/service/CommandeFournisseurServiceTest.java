package fr.epf.restaurant.service;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.StatutCommandeFournisseur;

public class CommandeFournisseurServiceTest {

    private CommandeFournisseurService service;
    private CommandeFournisseurDao cfDao;
    private JdbcTemplate jdbc;

    @BeforeEach
    public void setUp() {
        DataSource ds = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:schema.sql")
                .build();
        jdbc = new JdbcTemplate(ds);
        cfDao = new CommandeFournisseurDao(jdbc);
        service = new CommandeFournisseurService(cfDao, new StockService(new IngredientDao(jdbc)));

        jdbc.update("INSERT INTO FOURNISSEUR (id, nom, email) VALUES (1, 'Metro', 'm@m.fr')");
        jdbc.update("INSERT INTO INGREDIENT (id, nom, unite, stock_actuel, seuil_alerte) VALUES (50, 'Lait', 'L', 10.0, 5.0)");
    }

    @Test
    public void testRecevoirCommandeMetAJourLeStockIngredient() {
        CommandeFournisseur cmd = new CommandeFournisseur();
        cmd.setFournisseurId(1L);
        cmd.setStatut(StatutCommandeFournisseur.ENVOYEE);
        Long idCmd = cfDao.save(cmd);

        cfDao.addLigneCommande(idCmd, 50L, 20, 1.50);

        service.recevoirCommande(idCmd);

        Double stockFinal = jdbc.queryForObject("SELECT stock_actuel FROM INGREDIENT WHERE id = 50", Double.class);
        assertEquals(30.0, stockFinal);
    }

    @Test
    public void testRecevoirCommandeChangeStatutEnRecue() {
        CommandeFournisseur cmd = new CommandeFournisseur();
        cmd.setFournisseurId(1L);
        cmd.setStatut(StatutCommandeFournisseur.ENVOYEE);
        Long idCmd = cfDao.save(cmd);

        service.recevoirCommande(idCmd);

        String statut = jdbc.queryForObject("SELECT statut FROM COMMANDE_FOURNISSEUR WHERE id = ?", String.class, idCmd);
        assertEquals("RECUE", statut);
    }
}