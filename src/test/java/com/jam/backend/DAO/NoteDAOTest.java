package com.jam.backend.DAO;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jam.backend.Entities.Continuity;
import com.jam.backend.Entities.Universe;
import com.jam.backend.Entities.Note;
import com.jam.backend.Entities.Tag;
import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Util.ConnectionUtil;
import com.jam.backend.Util.DatabaseUtil;


public class NoteDAOTest {
    static TagDAO tagDAO;
    static NoteDAO noteDAO;
    static UniverseDAO universeDAO;
    static ContinuityDAO continuityDAO;
    public static final String DB_FILENAME = "./h2/test.db";
    public static final String DB_SETUP = "./h2/setup.txt";
    public static DatabaseUtil db_util = new DatabaseUtil();

    @BeforeEach
    void setupTests() {
        tagDAO = new TagDAO();
        noteDAO = new NoteDAO();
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
        Universe universe = universeDAO.create("Marvel");
        assertTrue(universeDAO.insert(universe));
        
        Continuity continuity = continuityDAO.create("MCU", universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        Note note = noteDAO.create("Spiderman's secret identity is Peter Parker");
        note.setUniverseId(universe.getId());
        note.setContinuityId(continuity.getId());
        assertTrue(noteDAO.insert(note));
    }

    @Test
    void insertBlankText() {
        Universe universe = universeDAO.create("Marvel");
        assertTrue(universeDAO.insert(universe));
        
        Continuity continuity = continuityDAO.create("MCU", universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        Note note = noteDAO.create("");
        note.setUniverseId(universe.getId());
        note.setContinuityId(continuity.getId());
        assertThrows(BadDataException.class, () -> noteDAO.insert(note));
    }

    @Test
    void insertNullNote() {
        assertThrows(BadDataException.class, () -> noteDAO.insert(null));
    }

    @Test
    void insertForUniverseThatDNE() {
        Universe universe = universeDAO.create("Marvel");
        assertTrue(universeDAO.insert(universe));
        
        Continuity continuity = continuityDAO.create("MCU", universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        Note note = noteDAO.create("Spiderman's secret identity is Peter Parker");
        note.setUniverseId(-1000);
        note.setContinuityId(continuity.getId());
        assertFalse(noteDAO.insert(note));
    }

    @Test
    void insertForContinuityThatDNE() {
        Universe universe = universeDAO.create("Marvel");
        assertTrue(universeDAO.insert(universe));

        Note note = noteDAO.create("Spiderman's secret identity is Peter Parker");
        note.setUniverseId(universe.getId());
        note.setContinuityId(-1000);
        assertFalse(noteDAO.insert(note));
    }

    @Test
    void insertForInvalidContinuityUniversePairing() {
        Universe universe = universeDAO.create("Marvel");
        assertTrue(universeDAO.insert(universe));
        Universe universe2 = universeDAO.create("DC");
        assertTrue(universeDAO.insert(universe2));
        
        Continuity continuity = continuityDAO.create("MCU", universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        Note note = noteDAO.create("Spiderman's secret identity is Peter Parker");
        note.setUniverseId(universe2.getId());
        note.setContinuityId(continuity.getId());
        assertFalse(noteDAO.insert(note));
    }

    @Test
    void insertForALL_CONTINUITIES() {
        Universe universe = universeDAO.create("Marvel");
        assertTrue(universeDAO.insert(universe));

        Note note = noteDAO.create("Spiderman's secret identity is Peter Parker");
        note.setUniverseId(universe.getId());
        note.setContinuityId(Continuity.ALL_CONTINUITIES);
        assertFalse(noteDAO.insert(note));
    }

    @Test
    void testGetNotesBySubstringAndTags() {

    }

    @Test
    void testGetNotesBySubstringAndTags2() {

    }

    @Test
    void testGetNotesByTag() {

    }

    @Test
    void testGetNotesByTag2() {

    }
}
