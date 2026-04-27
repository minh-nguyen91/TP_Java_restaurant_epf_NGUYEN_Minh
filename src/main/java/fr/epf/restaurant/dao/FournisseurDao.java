package fr.epf.restaurant.dao;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Fournisseur;

@Repository
public class FournisseurDao {

    private final JdbcTemplate jdbcTemplate;

    public FournisseurDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String FIND_ALL_QUERY = "SELECT id, nom, contact, email FROM fournisseur;";
    private static final String CREATE_QUERY = "INSERT INTO fournisseur(nom, contact, email) VALUES(?, ?, ?);";

    private final RowMapper<Fournisseur> fournisseurRowMapper = (rs, rowNum) -> {
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setId(rs.getLong("id"));
        fournisseur.setNom(rs.getString("nom"));
        fournisseur.setContact(rs.getString("contact"));
        fournisseur.setEmail(rs.getString("email"));
        return fournisseur;
    };

    public List<Fournisseur> findAll() {
        return jdbcTemplate.query(FIND_ALL_QUERY, fournisseurRowMapper);
    }

    public long save(Fournisseur fournisseur) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(CREATE_QUERY, new String[]{"id"});
            ps.setString(1, fournisseur.getNom());
            ps.setString(2, fournisseur.getContact()); // Nouveau
            ps.setString(3, fournisseur.getEmail());   // Nouveau
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public List<Map<String, Object>> findCatalogue(Long fournisseurId) {
        String sql =
            "SELECT i.id AS \"ingredientId\", i.nom AS \"ingredientNom\", i.unite AS \"ingredientUnite\", " +
            "fi.prix_unitaire AS \"prixUnitaire\" " +
            "FROM fournisseur_ingredient fi JOIN ingredient i ON fi.ingredient_id = i.id " +
            "WHERE fi.fournisseur_id = ?;";
        return jdbcTemplate.queryForList(sql, fournisseurId);
    }

    public java.util.Optional<Fournisseur> findById(Long id) {
        String sql = "SELECT id, nom, contact, email FROM fournisseur WHERE id = ?;";
        List<Fournisseur> results = jdbcTemplate.query(sql, fournisseurRowMapper, id);
        return results.stream().findFirst();
    }
}