package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
        // variables de connection
        private String userName = "root";
        private String password = "";
        private String serverName = "127.0.0.1";
        //String portNumber = "3306";
        private String portNumber = "3306"; // Port par défaut sur MAMP
        private String tableName = "personne";

        // il faut une base nommee testPersonne !
        private static String dbName = "testpersonne";
        private static Connection instance;
        // chargement du driver jdbc

    private DBConnection() throws SQLException {
        Properties connectionProps = new Properties();
        connectionProps.put("user", this.userName);

        connectionProps.put("password", this.password);
        String urlDB = "jdbc:mysql://" + this.serverName + ":";
        urlDB += this.portNumber + "/" + this.dbName;
        instance = DriverManager.getConnection(urlDB, connectionProps);
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (instance==null){
            new DBConnection();
        }
        return instance;
    }

    public static synchronized void setNomDB(String nomBD) throws SQLException { //J'ai changé le nom de la classe SetNom
        if (nomBD!=null && !nomBD.equals(dbName)){ //J'ai changé nomBD == null && nomBD != dbName
            dbName=nomBD;
            instance=null;
        }
    }
}

