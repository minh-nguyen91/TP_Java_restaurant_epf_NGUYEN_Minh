package fr.epf.restaurant.dao;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Ingredient;

@Repository
public class IngredientDao {

    private final JdbcTemplate jdbcTemplate;

    public IngredientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String FIND_ALL_QUERY =
    "SELECT id, nom, unite, stock_actuel, seuil_alerte FROM ingredient;";
    private static final String FIND_BY_ID_QUERY =
    "SELECT id, nom, unite, stock_actuel, seuil_alerte FROM ingredient WHERE id = ?;";
    private static final String FIND_SOUS_ALERTE_QUERY =
    "SELECT id, nom, unite, stock_actuel, seuil_alerte FROM ingredient WHERE stock_actuel < seuil_alerte;";
    private static final String UPDATE_STOCK_QUERY =
    "UPDATE ingredient SET stock_actuel = stock_actuel + ? WHERE id = ?;";

    private final RowMapper<Ingredient> ingredientRowMapper = (rs, rowNum) -> {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(rs.getLong("id"));
        ingredient.setNom(rs.getString("nom"));
        ingredient.setUnite(rs.getString("unite"));
        ingredient.setStockActuel(rs.getInt("stock_actuel"));
        ingredient.setSeuilAlerte(rs.getInt("seuil_alerte"));
        return ingredient;
    };

    public List<Ingredient> findAll() {
        return jdbcTemplate.query(
            FIND_ALL_QUERY, ingredientRowMapper);
    }

    public Optional<Ingredient> findById(Long id) {
        List<Ingredient> results = jdbcTemplate.query(
            FIND_BY_ID_QUERY, ingredientRowMapper, id);
        return results.stream().findFirst();
    }

    public List<Ingredient> findIngredientsSousAlerte() {
        return jdbcTemplate.query(
            FIND_SOUS_ALERTE_QUERY, ingredientRowMapper);
    }

    public void updateStock(Long id, int variationQuantite) {
        jdbcTemplate.update(
            UPDATE_STOCK_QUERY, variationQuantite, id);
    }

    public List<Map<String, Object>> findFournisseursEtPrix(Long ingredientId) {
        String sql =
            "SELECT f.id AS \"fournisseurId\", f.nom AS \"fournisseurNom\", fi.prix_unitaire AS \"prixUnitaire\" " +
            "FROM fournisseur_ingredient fi JOIN fournisseur f ON fi.fournisseur_id = f.id " +
            "WHERE fi.ingredient_id = ?;";
        return jdbcTemplate.queryForList(sql, ingredientId);
    }
}