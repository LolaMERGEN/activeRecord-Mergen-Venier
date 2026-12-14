package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Film {
    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne realisateur) {
        this.titre = titre;
        this.id = -1;
        this.id_real = (realisateur != null) ? realisateur.getId() : -1;
    }

    private Film(int id, String titre, int id_real) {
        this.id = id;
        this.titre = titre;
        this.id_real = id_real;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public int getId_real() {
        return id_real;
    }

    public static void createTable() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String createString = "CREATE TABLE IF NOT EXISTS film ("
                + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "titre VARCHAR(40) NOT NULL, "
                + "id_rea INT DEFAULT NULL, "
                + "FOREIGN KEY (id_rea) REFERENCES personne(id))";
        try (Statement stmt = connect.createStatement()) {
            stmt.executeUpdate(createString);
        }
    }

    public static void deleteTable() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String drop = "DROP TABLE IF EXISTS film";
        try (Statement stmt = connect.createStatement()) {
            stmt.executeUpdate(drop);
        }
    }

    public static Film findById(int id) throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "SELECT id, titre, id_rea FROM film WHERE id = ?";
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setInt(1, id);
            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    int idRea = rs.getInt("id_rea");
                    if (rs.wasNull()) {
                        idRea = -1;
                    }
                    return new Film(
                            rs.getInt("id"),
                            rs.getString("titre"),
                            idRea
                    );
                }
            }
        }
        return null;
    }

    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException {
        ArrayList<Film> films = new ArrayList<>();
        if (p == null || p.getId() == -1) {
            return films;
        }
        Connection connect = DBConnection.getConnection();
        String sql = "SELECT id, titre, id_rea FROM film WHERE id_rea = ?";
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setInt(1, p.getId());
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    films.add(new Film(
                            rs.getInt("id"),
                            rs.getString("titre"),
                            rs.getInt("id_rea")
                    ));
                }
            }
        }
        return films;
    }

    public Personne getRealisateur() throws SQLException {
        if (this.id_real == -1) {
            return null;
        }
        return Personne.findById(this.id_real);
    }

    public void save() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException();
        }
        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException();
        }
        Connection connect = DBConnection.getConnection();
        String sql = "INSERT INTO film (titre, id_rea) VALUES (?, ?)";
        try (PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            prep.setString(1, this.titre);
            prep.setInt(2, this.id_real);
            prep.executeUpdate();
            try (ResultSet rs = prep.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }
        }
    }

    private void update() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException();
        }
        Connection connect = DBConnection.getConnection();
        String sql = "UPDATE film SET titre = ?, id_rea = ? WHERE id = ?";
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setString(1, this.titre);
            prep.setInt(2, this.id_real);
            prep.setInt(3, this.id);
            prep.executeUpdate();
        }
    }

    public void delete() throws SQLException {
        if (this.id == -1) {
            return;
        }
        Connection connect = DBConnection.getConnection();
        String sql = "DELETE FROM film WHERE id = ?";
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setInt(1, this.id);
            prep.executeUpdate();
        }
        this.id = -1;
    }
}
