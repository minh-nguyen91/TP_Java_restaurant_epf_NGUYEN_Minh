package fr.epf.restaurant.service;

import java.util.List;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.AlerteStockDto;

public class GestionStockTest {

    private StockService stockService;
    private JdbcTemplate jdbc;

    @BeforeEach
    public void setUp() {
        DataSource ds = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:schema.sql")
                .build();
        jdbc = new JdbcTemplate(ds);
        stockService = new StockService(new IngredientDao(jdbc));
    }

    @Test
    public void testIngredientSousLeSeuilEstBienEnAlerte() {
        jdbc.update("INSERT INTO INGREDIENT (id, nom, unite, stock_actuel, seuil_alerte) VALUES (1, 'Sel', 'kg', 4.0, 5.0)");

        List<AlerteStockDto> alertes = stockService.verifierAlertes();

        assertEquals(1, alertes.size());
        assertEquals("Sel", alertes.get(0).getNomIngredient());
    }

    @Test
    public void testIngredientAuSeuilExactNEstPasEnAlerte() {
        jdbc.update("INSERT INTO INGREDIENT (id, nom, unite, stock_actuel, seuil_alerte) VALUES (2, 'Poivre', 'kg', 5.0, 5.0)");

        List<AlerteStockDto> alertes = stockService.verifierAlertes();

        assertEquals(0, alertes.size());
    }

    @Test
    public void testModifierStockMetBienAJourLaBase() {
        jdbc.update("INSERT INTO INGREDIENT (id, nom, unite, stock_actuel, seuil_alerte) VALUES (3, 'Sucre', 'kg', 10.0, 5.0)");

        stockService.modifierStock(3L, 5);

        Double nouveauStock = jdbc.queryForObject("SELECT stock_actuel FROM INGREDIENT WHERE id = 3", Double.class);
        assertEquals(15.0, nouveauStock);
    }
}