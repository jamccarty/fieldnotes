package com.jam.backend.DAO;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jam.backend.Entities.Continuity;
import com.jam.backend.Entities.Universe;
import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Util.ConnectionUtil;
import com.jam.backend.Util.DatabaseUtil;

public class ContinuityDAOTest {
    static ContinuityDAO continuityDAO;
    static UniverseDAO universeDAO;
    public static final String DB_FILENAME = "./h2/test.db";
    public static final String DB_SETUP = "./h2/setup.txt";
    public static DatabaseUtil db_util = new DatabaseUtil();

    @BeforeEach
    void setupTests() {
        continuityDAO = new ContinuityDAO();
        universeDAO = new UniverseDAO();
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
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(continuity));
    }

    @Test
    void insertValidWithSpaces() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "Marvel Cinematic Universe";
        Continuity continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(continuity));
    }

    @Test
    void insertTwoOfSameName() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        Continuity continuity2 = continuityDAO.create(continuity_name, universe.getId());
        boolean success2 = continuityDAO.insert(continuity2);
        assertFalse(success2);
    }

    @Test
    void insertBlankText() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "";
        Continuity continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(continuity));
    }

    @Test
    void insertInjectionAttack() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "NULL); INSERT INTO Universes (text) VALUES ('Zoolander'";
        Continuity continuity = continuityDAO.create(continuity_name);
        assertThrows(BadDataException.class, () -> continuityDAO.insert(continuity));
    }

    @Test
    void insertWithoutParent() {
        String continuity_name = "MCU";
        Continuity continuity = continuityDAO.create(continuity_name);
        assertThrows(BadDataException.class, () -> continuityDAO.insert(continuity));
    }

    @Test
    void insertWithInvalidParent() {
        String continuity_name = "MCU";
        Continuity continuity = continuityDAO.create(continuity_name, -1000);
        assertFalse(continuityDAO.insert(continuity));
    }

    @Test
    void testGetByIdAloneValid() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getById(expected_continuity.getId());
        assertNotNull(actual_continuity);
        assertEquals(expected_continuity.getId(), actual_continuity.getId());
        assertEquals(expected_continuity.getText(), actual_continuity.getText());
        assertEquals(expected_continuity.getParentId(), actual_continuity.getParentId());
    }

    @Test
    void testGetByIdAloneDNE() {
        Continuity actual_continuity = continuityDAO.getById(-1000);
        assertNull(actual_continuity);
    }

    @Test
    void testGetByIdAndParentIdValid() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getById(expected_continuity.getId(), universe.getId());
        assertNotNull(actual_continuity);
        assertEquals(expected_continuity.getId(), actual_continuity.getId());
        assertEquals(expected_continuity.getText(), actual_continuity.getText());
        assertEquals(expected_continuity.getParentId(), actual_continuity.getParentId());
    }

    @Test
    void testGetByIdAndParentId_ContinuityDNE() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getById(-1000, universe.getId());
        assertNull(actual_continuity);
    }

    @Test
    void testGetByParentIdValid() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> expected_continuities = new ArrayList<>();
        expected_continuities.add(continuityDAO.create("MCU", universe.getId()));
        expected_continuities.add(continuityDAO.create("616", universe.getId()));

        Continuity non_sibling = continuityDAO.create("DC vs Vampires", universe2.getId());
        assertTrue(continuityDAO.insert(non_sibling));

        for (Continuity c : expected_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getByParentId(universe.getId());
        assertNotNull(actual_continuities);
        assertEquals(expected_continuities.size(), actual_continuities.size());
    }

    @Test
    void testGetByParentId_ParentDNE() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        ArrayList<Continuity> other_continuities = new ArrayList<>();
        other_continuities.add(continuityDAO.create("MCU", universe.getId()));
        other_continuities.add(continuityDAO.create("616", universe.getId()));

        for (Continuity c : other_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getByParentId(-1000);
        assertNotNull(actual_continuities);
        assertEquals(0, actual_continuities.size());
    }

    @Test
    void testGetByTextAlone_Valid() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getByText(expected_continuity.getText());
        assertNotNull(actual_continuity);
        assertEquals(expected_continuity.getId(), actual_continuity.getId());
        assertEquals(expected_continuity.getText(), actual_continuity.getText());
        assertEquals(expected_continuity.getParentId(), actual_continuity.getParentId());
    }

    @Test
    void testGetByTextAlone_DNE() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getByText("asdkfjkdf");
        assertNull(actual_continuity);
    }

    @Test
    void testGetByTextAndParentID_Valid() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getByText(expected_continuity.getParentId(), expected_continuity.getText());
        assertNotNull(actual_continuity);
        assertEquals(expected_continuity.getId(), actual_continuity.getId());
        assertEquals(expected_continuity.getText(), actual_continuity.getText());
        assertEquals(expected_continuity.getParentId(), actual_continuity.getParentId());
    }

    @Test
    void testGetByTextAndParentId_ParentDNE() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getByText(-1000, expected_continuity.getText());
        assertNull(actual_continuity);
    }

    @Test
    void testGetByTextAndParentId_NoMatchesParentExists() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity expected_continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(expected_continuity));

        Continuity actual_continuity = continuityDAO.getByText(expected_continuity.getParentId(), "kdfjdkjf");
        assertNull(actual_continuity);
    }
        
    @Test
    void getBySubstringAlone_Valid() {
        String universe_name = "Marvel";
        Universe parent_universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(parent_universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> expected_continuities = new ArrayList<>();
        expected_continuities.add(continuityDAO.create("Marvel Cinematic Universe", parent_universe.getId()));
        expected_continuities.add(continuityDAO.create("616", parent_universe.getId()));

        Continuity non_sibling = continuityDAO.create("DC vs Vampires Universe", universe2.getId());
        assertTrue(continuityDAO.insert(non_sibling));

        for (Continuity c : expected_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring("Universe");
        assertNotNull(actual_continuities);
        assertEquals(2, actual_continuities.size());
    }

    @Test
    void testGetBySubstring_Uncapitalized() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> expected_continuities = new ArrayList<>();
        expected_continuities.add(continuityDAO.create("Marvel Cinematic Universe", universe.getId()));
        expected_continuities.add(continuityDAO.create("616", universe.getId()));

        Continuity non_sibling = continuityDAO.create("DC vs Vampires Universe", universe2.getId());
        assertTrue(continuityDAO.insert(non_sibling));

        for (Continuity c : expected_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring("universe");
        assertNotNull(actual_continuities);
        assertEquals(2, actual_continuities.size());
    }

    @Test
    void testGetBySubstring_NoMatches() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> continuities = new ArrayList<>();
        continuities.add(continuityDAO.create("Marvel Cinematic Universe", universe.getId()));
        continuities.add(continuityDAO.create("616", universe.getId()));
        continuities.add(continuityDAO.create("DC vs Vampires Universe", universe2.getId()));

        for (Continuity c : continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring("dfkjdfkjddfkjdfkjd");
        assertNotNull(actual_continuities);
        assertEquals(0, actual_continuities.size());
    }

    @Test
    void testGetBySubstring_GetAll() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> expected_continuities = new ArrayList<>();
        expected_continuities.add(continuityDAO.create("Marvel Cinematic Universe", universe.getId()));
        expected_continuities.add(continuityDAO.create("616", universe.getId()));
        expected_continuities.add(continuityDAO.create("DC vs Vampires Universe", universe2.getId()));

        for (Continuity c : expected_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring("");
        assertNotNull(actual_continuities);
        assertEquals(expected_continuities.size(), actual_continuities.size());
    }

    @Test
    void testGetBySubstringAndParent_Valid() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> continuities = new ArrayList<>();
        continuities.add(continuityDAO.create("Marvel Cinematic Universe", universe.getId()));
        continuities.add(continuityDAO.create("616", universe.getId()));

        Continuity non_sibling = continuityDAO.create("DC vs Vampires Universe", universe2.getId());
        assertTrue(continuityDAO.insert(non_sibling));

        for (Continuity c : continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring(universe.getId(), "Universe");
        assertNotNull(actual_continuities);
        assertEquals(1, actual_continuities.size());
    }

    @Test
    void testGetBySubstringAndParent_ParentDNE() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> expected_continuities = new ArrayList<>();
        expected_continuities.add(continuityDAO.create("Marvel Cinematic Universe", universe.getId()));
        expected_continuities.add(continuityDAO.create("616", universe.getId()));

        Continuity non_sibling = continuityDAO.create("DC vs Vampires Universe", universe2.getId());
        assertTrue(continuityDAO.insert(non_sibling));

        for (Continuity c : expected_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring(-1000, "Universe");
        assertNotNull(actual_continuities);
        assertEquals(0, actual_continuities.size());
    }

    @Test
    void testGetBySubstringAndParent_NoSubstringMatches() {
        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));

        ArrayList<Continuity> expected_continuities = new ArrayList<>();
        expected_continuities.add(continuityDAO.create("Marvel Cinematic Universe", universe.getId()));
        expected_continuities.add(continuityDAO.create("616", universe.getId()));

        Continuity non_sibling = continuityDAO.create("DC vs Vampires Universe", universe2.getId());
        assertTrue(continuityDAO.insert(non_sibling));

        for (Continuity c : expected_continuities) {
            assertTrue(continuityDAO.insert(c));
        }

        ArrayList<Continuity> actual_continuities = continuityDAO.getBySubstring(universe.getId(), "dfkjdfkdjkf");
        assertNotNull(actual_continuities);
        assertEquals(0, actual_continuities.size());
    }
}
