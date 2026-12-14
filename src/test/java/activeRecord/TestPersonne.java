package activeRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestPersonne {

    private Personne Lucas;
    private Personne Jason;
    private Personne Vicky;
    private Personne Mandy;

    @BeforeEach
    void setUp() throws SQLException {
        DBConnection.setNomDB("testpersonne");
        Personne.createTable();

        Lucas = new Personne("Lucas", "Steven");
        Jason = new Personne("Jason", "Ridley");
        Vicky = new Personne("Vicky", "Stanley");
        Mandy = new Personne("Mandy", "David");

        Lucas.save();
        Jason.save();
        Vicky.save();
        Mandy.save();
    }

    @AfterEach
    void Supp() throws SQLException {
        Personne.deleteTable();
    }

    @Test
    void testFindAll() throws SQLException {
        List<Personne> personnes = Personne.findAll();
        assertEquals(4, personnes.size());
        assertEquals("Lucas", personnes.get(0).getNom());
        assertEquals("Mandy", personnes.get(3).getNom());
    }

    @Test
    void testFindByIdExistant() throws SQLException {
        Personne p = Personne.findById(Jason.getId());
        assertNotNull(p);
        assertEquals("Jason", p.getNom());
        assertEquals("Ridley", p.getPrenom());
    }

    @Test
    void testFindByIdInexistant() throws SQLException {
        Personne p = Personne.findById(9999);
        assertNull(p);
    }

    @Test
    void testFindByName() throws SQLException {
        Personne autreJason = new Personne("Jason", "Tony");
        autreJason.save();

        List<Personne> Jasons = Personne.findByName("Jason");
        assertEquals(2, Jasons.size());

        List<Personne> inconnus = Personne.findByName("Inconnu");
        assertTrue(inconnus.isEmpty());
    }

    @Test
    void testSaveNew() throws SQLException {
        Personne mattia = new Personne("Donnie", "Brian");
        assertEquals(-1, mattia.getId());
        mattia.save();
        assertTrue(mattia.getId() > 0);

        Personne fromDb = Personne.findById(mattia.getId());
        assertNotNull(fromDb);
        assertEquals("Donnie", fromDb.getNom());
        assertEquals("Brian", fromDb.getPrenom());
    }

    @Test
    void testSaveUpdate() throws SQLException {
        int idAvant = Vicky.getId();
        Vicky.setNom("VickyModif");
        Vicky.setPrenom("StanleyModif");
        Vicky.save();

        assertEquals(idAvant, Vicky.getId());
        Personne fromDb = Personne.findById(idAvant);
        assertNotNull(fromDb);
        assertEquals("VickyModif", fromDb.getNom());
        assertEquals("StanleyModif", fromDb.getPrenom());
        assertEquals(4, Personne.findAll().size());
    }

    @Test
    void testDelete() throws SQLException {
        int idSupprime = Mandy.getId();
        Mandy.delete();

        assertEquals(-1, Mandy.getId());
        assertNull(Personne.findById(idSupprime));
        assertEquals(3, Personne.findAll().size());
    }
}
