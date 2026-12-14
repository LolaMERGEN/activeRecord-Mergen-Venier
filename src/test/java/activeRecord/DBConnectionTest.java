package activeRecord;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DBConnectionTest {
    private Connection connexion1;
    private Connection connexion2;

    @BeforeEach
    void setUp() throws SQLException {
        connexion1 = DBConnection.getConnection();
        connexion2 = DBConnection.getConnection();
    }

    @Test
    void getConnectionTest() throws SQLException {
        assertInstanceOf(Connection.class, connexion1);
        assertEquals(connexion1, connexion2);
    }

    @Test
    void setNomTest() throws SQLException {
        DBConnection.setNomDB("base2");
        Connection connexion3 = DBConnection.getConnection();
        assertNotEquals(connexion1, connexion3); //J'ai changé assetEquals(connexion3, connexion1)
    }
}