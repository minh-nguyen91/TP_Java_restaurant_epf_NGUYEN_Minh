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

import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.StatutCommandeClient;

@Repository
public class CommandeClientDao {

    private final JdbcTemplate jdbcTemplate;

    public CommandeClientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String CREATE_COMMANDE_QUERY =
    "INSERT INTO commande_client(client_id, statut) VALUES(?, ?);";

    private static final String INSERT_LIGNE_QUERY =
    "INSERT INTO ligne_commande_client(commande_client_id, plat_id, quantite) VALUES(?, ?, ?);";

    private static final String UPDATE_STATUT_QUERY =
    "UPDATE commande_client SET statut = ? WHERE id = ?;";

    private static final String FIND_BY_ID_QUERY =
    "SELECT id, client_id, date_commande, statut FROM commande_client WHERE id = ?;";

    private static final String FIND_ALL_QUERY =
    "SELECT id, client_id, date_commande, statut FROM commande_client;";

    private final RowMapper<CommandeClient> commandeRowMapper = (rs, rowNum) -> {
        CommandeClient commande = new CommandeClient();
        commande.setId(rs.getLong("id"));
        commande.setClientId(rs.getLong("client_id"));

        if (rs.getTimestamp("date_commande") != null) {
            commande.setDateCommande(rs.getTimestamp("date_commande").toLocalDateTime());
        }

        commande.setStatut(StatutCommandeClient.valueOf(rs.getString("statut")));
        return commande;
    };

    public long save(CommandeClient commande) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(CREATE_COMMANDE_QUERY, new String[]{"id"});
            ps.setLong(1, commande.getClientId());
            ps.setString(2, commande.getStatut().name());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public void addLigneCommande(Long commandeId, Long platId, Integer quantite) {
        jdbcTemplate.update(INSERT_LIGNE_QUERY, commandeId, platId, quantite);
    }

    public void updateStatut(Long commandeId, StatutCommandeClient nouveauStatut) {
        jdbcTemplate.update(UPDATE_STATUT_QUERY, nouveauStatut.name(), commandeId);
    }

    public Optional<CommandeClient> findById(Long id) {
        List<CommandeClient> results = jdbcTemplate.query(FIND_BY_ID_QUERY, commandeRowMapper, id);
        return results.stream().findFirst();
    }

    public List<CommandeClient> findAll() {
        return jdbcTemplate.query(FIND_ALL_QUERY, commandeRowMapper);
    }

    public List<CommandeClient> findByStatut(StatutCommandeClient statut) {
        String sql = "SELECT id, client_id, date_commande, statut FROM commande_client WHERE statut = ?;";
        return jdbcTemplate.query(sql, commandeRowMapper, statut.name());
    }

    public List<Map<String, Object>> findLignesByCommandeId(Long commandeId) {
        String sql =
        "SELECT plat_id AS \"platId\", quantite AS \"quantite\" " +
        "FROM ligne_commande_client WHERE commande_client_id = ?;";
        return jdbcTemplate.queryForList(sql, commandeId);
    }

    public void delete(Long id) {
        jdbcTemplate.update("DELETE FROM ligne_commande_client WHERE commande_client_id = ?;", id);
        jdbcTemplate.update("DELETE FROM commande_client WHERE id = ?;", id);
    }
}