package fr.epf.restaurant.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Client;

@Repository
public class ClientDao {

    private final JdbcTemplate jdbcTemplate;

    public ClientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String CREATE_CLIENT_QUERY =
    "INSERT INTO client(nom, prenom, email, telephone) VALUES(?, ?, ?, ?);";
    private static final String DELETE_CLIENT_QUERY =
    "DELETE FROM client WHERE id=?;";
    private static final String FIND_CLIENT_QUERY =
    "SELECT id, nom, prenom, email, telephone FROM client WHERE id=?;";
    private static final String FIND_CLIENTS_QUERY =
    "SELECT id, nom, prenom, email, telephone FROM client;";

    private final RowMapper<Client> clientRowMapper = (rs, rowNum) -> {
        Client client = new Client();
        client.setId(rs.getLong("id"));
        client.setNom(rs.getString("nom"));
        client.setPrenom(rs.getString("prenom"));
        client.setEmail(rs.getString("email"));
        client.setTelephone(rs.getString("telephone"));
        return client;
    };

    public long create(Client client) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                CREATE_CLIENT_QUERY, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return key.longValue();
        } else {
            return 0L;
        }
    }

    public long delete(Client client) {
        return jdbcTemplate.update(
            DELETE_CLIENT_QUERY, client.getId());
    }

    public Optional<Client> findById(long id) {
        List<Client> results = jdbcTemplate.query(
            FIND_CLIENT_QUERY, clientRowMapper, id);

        return results.stream().findFirst();
    }

    public List<Client> findAll() {
        return jdbcTemplate.query(
            FIND_CLIENTS_QUERY, clientRowMapper);
    }
}