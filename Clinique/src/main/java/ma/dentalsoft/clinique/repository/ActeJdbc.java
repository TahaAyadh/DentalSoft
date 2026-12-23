package ma.dentalsoft.clinique.repository;

import ma.dentalsoft.clinique.domain.Acte;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ActeJdbc implements ActeDAO {
    private final DataSource dataSource;

    public ActeJdbc(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public Optional<Acte> findById(Long id) {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT id, code, libelle, tarif, actif FROM acte WHERE id = ?")) {
            statement.setLong(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(lire(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture de l'acte impossible.", e);
        }
    }

    @Override
    public List<Acte> findAll() {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT id, code, libelle, tarif, actif FROM acte ORDER BY libelle, id");
             var rows = statement.executeQuery()) {
            List<Acte> actes = new ArrayList<>();
            while (rows.next()) {
                actes.add(lire(rows));
            }
            return actes;
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture du référentiel impossible.", e);
        }
    }

    @Override
    public Acte save(Acte acte) {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "INSERT INTO acte (code, libelle, tarif, actif) VALUES (?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            renseignerActe(statement, acte);
            statement.setBoolean(4, acte.isActif());
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Identifiant généré introuvable.");
                }
                acte.setId(keys.getLong(1));
                return acte;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Création de l'acte impossible.", e);
        }
    }

    @Override
    public void update(Acte acte) {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "UPDATE acte SET code = ?, libelle = ?, tarif = ? WHERE id = ?")) {
            renseignerActe(statement, acte);
            statement.setLong(4, acte.getId());
            verifierMiseAJour(statement, acte.getId());
        } catch (SQLException e) {
            throw new IllegalStateException("Modification de l'acte impossible.", e);
        }
    }

    @Override
    public void updateActif(Long id, boolean actif) {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("UPDATE acte SET actif = ? WHERE id = ?")) {
            statement.setBoolean(1, actif);
            statement.setLong(2, id);
            verifierMiseAJour(statement, id);
        } catch (SQLException e) {
            throw new IllegalStateException("Modification de l'état de l'acte impossible.", e);
        }
    }

    private static void verifierMiseAJour(PreparedStatement statement, Long id) throws SQLException {
        if (statement.executeUpdate() == 0) {
            try (var recherche = statement.getConnection().prepareStatement("SELECT id FROM acte WHERE id = ?")) {
                recherche.setLong(1, id);
                try (var rows = recherche.executeQuery()) {
                    if (!rows.next()) {
                        throw new IllegalArgumentException("Acte introuvable.");
                    }
                }
            }
        }
    }

    private static void renseignerActe(PreparedStatement statement, Acte acte) throws SQLException {
        statement.setString(1, acte.getCode());
        statement.setString(2, acte.getLibelle());
        statement.setBigDecimal(3, acte.getPrix());
    }

    private static Acte lire(ResultSet rows) throws SQLException {
        Acte acte = new Acte();
        acte.setId(rows.getLong("id"));
        acte.setCode(rows.getString("code"));
        acte.setLibelle(rows.getString("libelle"));
        acte.setPrix(rows.getBigDecimal("tarif"));
        acte.setActif(rows.getBoolean("actif"));
        return acte;
    }
}
