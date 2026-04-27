package fr.epf.restaurant.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Plat;

@Repository
public class PlatDao {

    private final JdbcTemplate jdbcTemplate;

    public PlatDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String FIND_ALL_QUERY =
    "SELECT id, nom, description, prix FROM plat;";
    private static final String FIND_BY_ID_QUERY =
    "SELECT id, nom, description, prix FROM plat WHERE id = ?;";
    private static final String CREATE_QUERY =
    "INSERT INTO plat(nom, description, prix) VALUES(?, ?, ?);";

    private final RowMapper<Plat> platRowMapper = (rs, rowNum) -> {
        Plat plat = new Plat();
        plat.setId(rs.getLong("id"));
        plat.setNom(rs.getString("nom"));
        plat.setDescription(rs.getString("description"));
        plat.setPrix(rs.getDouble("prix"));
        return plat;
    };

    public List<Plat> findAll() {
        return jdbcTemplate.query(FIND_ALL_QUERY, platRowMapper);
    }

    public Optional<Plat> findById(Long id) {
        List<Plat> results = jdbcTemplate.query(FIND_BY_ID_QUERY, platRowMapper, id);
        return results.stream().findFirst();
    }

    public long save(Plat plat) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                CREATE_QUERY, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, plat.getNom());
            ps.setDouble(2, plat.getPrix());
            ps.setString(3, plat.getDescription());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public List<Map<String, Object>> findRecetteByPlatId(Long platId) {
        String sql =
        "SELECT ingredient_id AS \"ingredientId\", quantite_requise AS \"quantite\" " +
        "FROM plat_ingredient WHERE plat_id = ?;";
        return jdbcTemplate.queryForList(sql, platId);
    }
}