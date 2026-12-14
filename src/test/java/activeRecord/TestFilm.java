package activeRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestFilm {

    private Personne spielberg;
    private Personne scott;
    private Personne kubrick;
    private Personne fincher;

    private Film archePerdue;
    private Film alien;
    private Film templeMaudit;
    private Film bladeRunner;

    @BeforeEach
    void setUp() throws SQLException, RealisateurAbsentException {
        DBConnection.setNomDB("testpersonne");
        Personne.createTable();
        Film.createTable();

        spielberg = new Personne("Spielberg", "Steven");
        scott = new Personne("Scott", "Ridley");
        kubrick = new Personne("Kubrick", "Stanley");
        fincher = new Personne("Fincher", "David");

        spielberg.save();
        scott.save();
        kubrick.save();
        fincher.save();

        archePerdue = new Film("Arche perdue", spielberg);
        alien = new Film("Alien", scott);
        templeMaudit = new Film("Temple Maudit", spielberg);
        bladeRunner = new Film("Blade Runner", scott);

        archePerdue.save();
        alien.save();
        templeMaudit.save();
        bladeRunner.save();
    }

    @AfterEach
    void tearDown() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }

    @Test
    void testFindByIdExistant() throws SQLException {
        Film f = Film.findById(alien.getId());
        assertNotNull(f);
        assertEquals("Alien", f.getTitre());
        assertEquals(scott.getId(), f.getId_real());
    }

    @Test
    void testFindByIdInexistant() throws SQLException {
        Film f = Film.findById(9999);
        assertNull(f);
    }

    @Test
    void testGetRealisateur() throws SQLException {
        Personne real = archePerdue.getRealisateur();
        assertNotNull(real);
        assertEquals(spielberg.getId(), real.getId());
        assertEquals("Spielberg", real.getNom());
        assertEquals("Steven", real.getPrenom());
    }

    @Test
    void testSaveNew() throws SQLException, RealisateurAbsentException {
        Film orange = new Film("Orange Mecanique", kubrick);
        assertEquals(-1, orange.getId());
        orange.save();
        assertTrue(orange.getId() > 0);

        Film fromDb = Film.findById(orange.getId());
        assertNotNull(fromDb);
        assertEquals("Orange Mecanique", fromDb.getTitre());
        assertEquals(kubrick.getId(), fromDb.getId_real());
    }

    @Test
    void testSaveUpdate() throws SQLException, RealisateurAbsentException {
        int idAvant = bladeRunner.getId();
        bladeRunner.setTitre("Blade Runner 2049");
        bladeRunner.save();

        assertEquals(idAvant, bladeRunner.getId());
        Film fromDb = Film.findById(idAvant);
        assertNotNull(fromDb);
        assertEquals("Blade Runner 2049", fromDb.getTitre());
    }

    @Test
    void testDelete() throws SQLException {
        int idSupprime = templeMaudit.getId();
        templeMaudit.delete();

        assertEquals(-1, templeMaudit.getId());
        assertNull(Film.findById(idSupprime));
    }

    @Test
    void testFindByRealisateur() throws SQLException {
        List<Film> filmsSpielberg = Film.findByRealisateur(spielberg);
        assertEquals(2, filmsSpielberg.size());

        List<Film> filmsFincher = Film.findByRealisateur(fincher);
        assertTrue(filmsFincher.isEmpty());
    }

    @Test
    void testFilmAvecRealisateurHorsBase() throws SQLException, RealisateurAbsentException {
        Personne realHorsBase = new Personne("Tarantino", "Quentin");
        assertEquals(-1, realHorsBase.getId());

        Film pulpFiction = new Film("Pulp Fiction", realHorsBase);
        assertEquals(-1, pulpFiction.getId_real());
        assertNull(pulpFiction.getRealisateur());
        assertTrue(Film.findByRealisateur(realHorsBase).isEmpty());

        assertThrows(RealisateurAbsentException.class, pulpFiction::save);

        realHorsBase.save();
        Film reservoirDogs = new Film("Reservoir Dogs", realHorsBase);
        reservoirDogs.save();
        assertTrue(reservoirDogs.getId() > 0);
        assertNotNull(reservoirDogs.getRealisateur());
        assertEquals("Tarantino", reservoirDogs.getRealisateur().getNom());
    }
}
