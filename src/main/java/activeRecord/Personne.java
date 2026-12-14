package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Personne {
    private int id = -1;
    private String nom;
    private String prenom;

    public Personne(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    private Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }


    public static ArrayList<Personne> findAll() throws SQLException {
        ArrayList<Personne> personnes = new ArrayList<>();

        Connection connect = DBConnection.getConnection();
        PreparedStatement prep = connect.prepareStatement("SELECT * FROM personne"); //recup toutes les colonnes de toutes les lignes de la table personne
        ResultSet rs = prep.executeQuery(); //objet qui contient les résultats de la requête SQL

        while (rs.next()) { //continuer tant qu'il trouve des lignes
            int id = rs.getInt("id");
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");

            Personne p = new Personne(id, nom, prenom);
            personnes.add(p);
        }

        return personnes;
    }


    public static Personne findById(int id) throws SQLException {
        Connection connect = DBConnection.getConnection();
        PreparedStatement prep = connect.prepareStatement(
                "SELECT * FROM personne WHERE id = ?"
        ); //On extrait la personne dont l'identifiant correspond à celui recherché

        prep.setInt(1, id); //On remplace le "?" par l'id en paramètre

        ResultSet rs = prep.executeQuery();

        if (rs.next()) { //S'il existe une ligne avec l'id demandé
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");

            return new Personne(id, nom, prenom);
        }

        return null;
    }

    public static ArrayList<Personne> findByName(String nom) throws SQLException {
        ArrayList<Personne> personnes = new ArrayList<>(); //On crée une liste car plusieurs personnes peuvent avoir le même nom contrairement à l'id

        Connection connect = DBConnection.getConnection();
        PreparedStatement prep = connect.prepareStatement(
                "SELECT * FROM personne WHERE nom = ?"
        );  //On extrait les personnes dont le nom correspond à celui recherché

        prep.setString(1, nom); //On remplace le "?" par le nom en paramètre

        ResultSet rs = prep.executeQuery();

        while (rs.next()) { //continuer tant qu'il trouve des lignes
            int id = rs.getInt("id");
            String prenom = rs.getString("prenom");

            Personne p = new Personne(id, nom, prenom);
            personnes.add(p);
        }

        return personnes;
    }

    public static void createTable() throws SQLException {
        Connection connect = DBConnection.getConnection();

        PreparedStatement prep = connect.prepareStatement(
                "CREATE TABLE IF NOT EXISTS personne (" +
                        "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                        "nom VARCHAR(40) NOT NULL, " +
                        "prenom VARCHAR(40) NOT NULL)"
        );

        prep.executeUpdate();
    }

    public static void deleteTable() throws SQLException {
        Connection connect = DBConnection.getConnection();

        PreparedStatement prep = connect.prepareStatement(
                "DROP TABLE IF EXISTS personne"
        );

        prep.executeUpdate();
    }

    public void delete() throws SQLException {
        Connection connect = DBConnection.getConnection();

        PreparedStatement prep = connect.prepareStatement(
                "DELETE FROM personne WHERE id = ?"
        ); //Supprime la personne sur laquelle la méthode est appelée de part son id

        prep.setInt(1, this.id); //On remplace le "?" par l'id de la personne

        prep.executeUpdate();

        this.id = -1;
    }

    public void save() throws SQLException {
        Connection connect = DBConnection.getConnection();

        if (this.id == -1) { //la personne n'existe pas encore dans la table
            PreparedStatement prep = connect.prepareStatement(
                    "INSERT INTO personne (nom, prenom) VALUES (?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS //demande à JDBC de récupérer l'identifiant généré automatiquement par la base
            ); //ajoute une nouvelle ligne dans la table

            prep.setString(1, this.nom); //Remplace le premier "?" par le nom de la personne
            prep.setString(2, this.prenom); //Remplace le second "?" par le prenom de la personne
            prep.executeUpdate();

            ResultSet rs = prep.getGeneratedKeys(); //récupère l'identifiant

            if (rs.next()) {
                this.id = rs.getInt(1); //met à jour l'identifiant de notre objet avec celui attribué par la base.
            }

        } else {
            PreparedStatement prep = connect.prepareStatement(
                    "UPDATE personne SET nom = ?, prenom = ? WHERE id = ?"
            ); //Modifie le nom et le prenom de la personne

            prep.setString(1, this.nom); //Remplace le premier "?" par le nom de la personne
            prep.setString(2, this.prenom); //Remplace le deuxième "?" par le prenom de la personne
            prep.setInt(3, this.id); //Remplace le troisième "?" par l'id de la personne

            prep.executeUpdate();
        }
    }
}
