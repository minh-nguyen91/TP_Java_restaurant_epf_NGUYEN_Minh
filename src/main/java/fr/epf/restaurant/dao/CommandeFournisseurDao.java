package fr.epf.restaurant.dao;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.StatutCommandeFournisseur;

@Repository
public class CommandeFournisseurDao {

    private final JdbcTemplate jdbcTemplate;

    public CommandeFournisseurDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String CREATE_COMMANDE_QUERY =
        "INSERT INTO commande_fournisseur(fournisseur_id, statut) VALUES(?, ?);";

    private static final String INSERT_LIGNE_QUERY =
        "INSERT INTO ligne_commande_fournisseur(commande_fournisseur_id, ingredient_id, quantite_commandee, " +
        "prix_unitaire) VALUES(?, ?, ?, ?);";

    private static final String UPDATE_STATUT_QUERY =
        "UPDATE commande_fournisseur SET statut = ? WHERE id = ?;";

    private static final String FIND_BY_ID_QUERY =
        "SELECT id, fournisseur_id, date_commande, statut FROM commande_fournisseur WHERE id = ?;";

    private static final String FIND_ALL_QUERY =
        "SELECT id, fournisseur_id, date_commande, statut FROM commande_fournisseur;";

    private final RowMapper<CommandeFournisseur> commandeRowMapper = (rs, rowNum) -> {
        CommandeFournisseur commande = new CommandeFournisseur();
        commande.setId(rs.getLong("id"));
        commande.setFournisseurId(rs.getLong("fournisseur_id"));

        if (rs.getTimestamp("date_commande") != null) {
            commande.setDateCommande(rs.getTimestamp("date_commande").toLocalDateTime());
        }

        commande.setStatut(StatutCommandeFournisseur.valueOf(rs.getString("statut")));
        return commande;
    };

    public long save(CommandeFournisseur commande) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(CREATE_COMMANDE_QUERY, new String[]{"id"});
            ps.setLong(1, commande.getFournisseurId());
            ps.setString(2, commande.getStatut().name());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public void addLigneCommande(Long commandeId, Long ingredientId, Integer quantite, Double prixUnitaire) {
        jdbcTemplate.update(INSERT_LIGNE_QUERY, commandeId, ingredientId, quantite, prixUnitaire);
    }

    public void updateStatut(Long commandeId, StatutCommandeFournisseur nouveauStatut) {
        jdbcTemplate.update(UPDATE_STATUT_QUERY, nouveauStatut.name(), commandeId);
    }

    public Optional<CommandeFournisseur> findById(Long id) {
        List<CommandeFournisseur> results = jdbcTemplate.query(FIND_BY_ID_QUERY, commandeRowMapper, id);
        return results.stream().findFirst();
    }

    public List<CommandeFournisseur> findAll() {
        return jdbcTemplate.query(FIND_ALL_QUERY, commandeRowMapper);
    }

    public List<Map<String, Object>> findLignesByCommandeId(Long commandeId) {
        String sql =
            "SELECT ingredient_id AS \"ingredientId\", quantite_commandee AS \"quantiteCommandee\", " +
            "prix_unitaire AS \"prixUnitaire\" FROM ligne_commande_fournisseur " +
            "WHERE commande_fournisseur_id = ?;";
        return jdbcTemplate.queryForList(sql, commandeId);
    }

    public void delete(Long id) {
        jdbcTemplate.update("DELETE FROM ligne_commande_fournisseur WHERE commande_fournisseur_id = ?;", id);
        jdbcTemplate.update("DELETE FROM commande_fournisseur WHERE id = ?;", id);
    }
}