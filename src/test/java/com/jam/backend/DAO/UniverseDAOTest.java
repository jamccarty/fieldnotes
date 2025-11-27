package com.jam.backend.DAO;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jam.backend.Entities.Universe;
import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Util.ConnectionUtil;
import com.jam.backend.Util.DatabaseUtil;

public class UniverseDAOTest {
    static UniverseDAO dao;
    public static final String DB_FILENAME = "./h2/test.db";
    public static final String DB_SETUP = "./h2/setup.txt";
    public static DatabaseUtil db_util = new DatabaseUtil();

    @BeforeEach
    void setupTests() {
        dao = new UniverseDAO();
        try {
            db_util.createDatabase(DB_FILENAME, DB_SETUP);
        } catch (Exception e) {
            System.out.println("Failed in setup");
        }
    }

    @AfterEach
    void destroy() {
        db_util.deleteDatabase(DB_FILENAME);
        try {
            ConnectionUtil.closeConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        File dbFile = new File(DB_FILENAME);
        if (dbFile.exists()) {
            boolean deleted = dbFile.delete();
            if (deleted) {
                System.out.println("Database file deleted successfully.");
            } else {
                System.out.println("Failed to delete database file. It might still be in use.");
            }
        }
    }

    @Test
    void insertValid() {
        String text = "Marvel";
        Universe universe = dao.create(text);
        boolean success = dao.insert(universe);
        assertTrue(success);
    }

    @Test
    void insertValidWithSpaces() {
        String text = "Magic Mike Universe";
        Universe universe = dao.create(text);
        boolean success = dao.insert(universe);
        assertTrue(success);
    }

    @Test
    void insertTwoOfSameName() {
        String text = "DC";
        Universe universe = dao.create(text);
        boolean success = dao.insert(universe);
        assertTrue(success);

        Universe universe2 = dao.create(text);
        boolean success2 = dao.insert(universe2);
        assertFalse(success2);
    }

    @Test
    void insertBlankText() {
        String text = "";
        Universe universe = dao.create(text);
        assertThrows(BadDataException.class, () -> dao.insert(universe));
    }

    @Test
    void insertInjectionAttack() {
        String text = "NULL); INSERT INTO Universes (text) VALUES ('Zoolander'";
        Universe universe = dao.create(text);
        assertThrows(BadDataException.class, () -> dao.insert(universe));
    }

    @Test
    void getByIdValid() {
        String text = "MCU";
        Universe universe = dao.create(text);
        boolean success = dao.insert(universe);
        assertTrue(success);

        int id = universe.getId();
        Universe got_universe = dao.getById(id, true);
        assertNotNull(got_universe);
        assertEquals(universe.getText(), got_universe.getText());
    }

    @Test
    void getByIdValid_Text_With_Spaces() {
        String text = "Ratatouille Universe";
        Universe universe = dao.create(text);
        boolean success = dao.insert(universe);
        assertTrue(success);

        int id = universe.getId();
        Universe got_universe = dao.getById(id, true);
        assertNotNull(got_universe);
        assertEquals(universe.getText(), got_universe.getText());
    }

    @Test
    void getByIdNonexistant() {
        int id = -1;
        Universe got_universe = dao.getById(id);
        assertNull(got_universe);
    }

    @Test
    void getBySubstringValid() {
        ArrayList<Universe> expected_universes = new ArrayList<>();
        expected_universes.add(dao.create("Paul's World"));
        expected_universes.add(dao.create("Jessie's World"));
        expected_universes.add(dao.create("Bruno's World"));

        Universe additional = dao.create("zooweemama");

        assertTrue(dao.insert(additional));

        for (Universe u : expected_universes) {
            assertTrue(dao.insert(u));
        }

        ArrayList<Universe> actual_universes = dao.getBySubstring("World");

        assertEquals(expected_universes.size(), actual_universes.size());
    }

    @Test
    void getByUncapitalizedSubstring() {
        ArrayList<Universe> expected_universes = new ArrayList<>();
        expected_universes.add(dao.create("Star Trek"));
        expected_universes.add(dao.create("Star Wars"));

        Universe additional = dao.create("zooweemama");

        assertTrue(dao.insert(additional));

        for (Universe u : expected_universes) {
            assertTrue(dao.insert(u));
        }

        ArrayList<Universe> actual_universes = dao.getBySubstring("star");

        assertEquals(expected_universes.size(), actual_universes.size());
    }

    @Test
    void getBySubstring_NoMatches() {
        ArrayList<Universe> actual_universes = dao.getBySubstring("dfkjdkfjd");
        assertNotNull(actual_universes);
        assertEquals(0, actual_universes.size());
    }

    @Test
    void getBySubstringReturnAll() {
        ArrayList<Universe> expected_universes = new ArrayList<>();
        expected_universes.add(dao.create("DC Comics"));
        expected_universes.add(dao.create("Marvel Comics"));
        expected_universes.add(dao.create("Diary of a Wimpy Kid"));
        expected_universes.add(dao.create("Greek Mythology"));

        for (Universe u : expected_universes) {
            assertTrue(dao.insert(u));
        }

        ArrayList<Universe> actual_universes = dao.getBySubstring("");

        assertEquals(expected_universes.size(), actual_universes.size());
    }

    @Test
    void getByTextValid() {
        String text = "Spongebob Cinematic Universe";
        Universe expectedUniverse = dao.create(text);

        assertTrue(dao.insert(expectedUniverse));

        Universe actualUniverse = dao.getByText(text);

        assertNotNull(actualUniverse);
        assertEquals(expectedUniverse.getId(), actualUniverse.getId());
        assertEquals(expectedUniverse.getText(), actualUniverse.getText());
    }

    @Test
    void getByTextDNE() {
        Universe actualUniverse = dao.getByText("hubba bubba");
        assertNull(actualUniverse);
    }

    @Test
    void getByTextBlank() {
        Universe actualUniverse = dao.getByText("");
        assertNull(actualUniverse);
    }

    @Test
    void updateValid() {
        Universe expected_universe = dao.create("Marvel");
        assertTrue(dao.insert(expected_universe));

        expected_universe.setText("Marvel Comics");
        assertTrue(dao.update(expected_universe.getId(), expected_universe));

        Universe actual_universe = dao.getById(expected_universe.getId());
        assertEquals(expected_universe.getId(), actual_universe.getId());
        assertEquals(expected_universe.getText(), actual_universe.getText());
    }

    @Test
    void updateDNE() {
        Universe universe = dao.create("Marvel");
        assertFalse(dao.update(-1000, universe));
    }

    @Test
    void updateBadData() {
        Universe universe = dao.create("Marvel");
        assertTrue(dao.insert(universe));

        universe.setText(null);
        assertThrows(BadDataException.class, () -> dao.update(universe.getId(), universe));
    }

    @Test
    void deleteValid() {
        Universe universe = dao.create("Marvel");
        assertTrue(dao.insert(universe));
        Universe check_universe = dao.getById(universe.getId());
        assertNotNull(check_universe);
        assertTrue(dao.delete(universe.getId()));
    }

    @Test
    void deleteDNE() {
        assertFalse(dao.delete(-1000));
    }
}