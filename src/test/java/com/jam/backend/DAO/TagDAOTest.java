package com.jam.backend.DAO;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jam.backend.Entities.Note;
import com.jam.backend.Entities.Tag;
import com.jam.backend.Entities.Universe;
import com.jam.backend.Entities.Continuity;

import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Util.ConnectionUtil;
import com.jam.backend.Util.DatabaseUtil;

public class TagDAOTest {
    static TagDAO dao;
    public static final String DB_FILENAME = "./h2/test.db";
    public static final String DB_SETUP = "./h2/setup.txt";
    public static DatabaseUtil db_util = new DatabaseUtil();

    @BeforeEach
    void setupTests() {
        dao = new TagDAO();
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
        String text = "Characters";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);
    }

    @Test
    void insertValidWithSpaces() {
        String text = "Magic Mike";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);
    }

    @Test
    void insertTwoOfSameName() {
        String text = "Lore";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);

        Tag tag2 = dao.create(text);
        boolean success2 = dao.insert(tag2);
        assertFalse(success2);
    }

    @Test
    void insertBlankText() {
        String text = "";
        Tag tag = dao.create(text);
        assertThrows(BadDataException.class, () ->dao.insert(tag));
    }

    @Test
    void insertInjectionAttack() {
        String text = "NULL); INSERT INTO Universes (text) VALUES ('Zoolander'";
        Tag tag = dao.create(text);
        assertThrows(BadDataException.class, () -> dao.insert(tag));
    }

    @Test
    void getByIdValid() {
        String text = "Yowzah";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);

        int id = tag.getId();
        Tag gotten_tag = dao.getById(id, true);
        assertNotNull(gotten_tag);
        assertEquals(tag.getText(), gotten_tag.getText());
    }

    @Test
    void getById_Text_With_Spaces() {
        String text = "Yowzah bobowzah";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);

        int id = tag.getId();
        Tag gotten_tag = dao.getById(id, true);
        assertNotNull(gotten_tag);
        assertEquals(tag.getText(), gotten_tag.getText());
    }

    @Test
    void getById_DNE() {
        int id = -1;
        Tag gotten_tag = dao.getById(id, true);
        assertNull(gotten_tag);
    }

    @Test
    void getBySubstringValid() {
        ArrayList<Tag> expected_tags = new ArrayList<>();
        expected_tags.add(dao.create("Cassandra Sandsmark"));
        expected_tags.add(dao.create("Cassandra Cain"));

        Tag additional = dao.create("Tim Drake");

        assertTrue(dao.insert(additional));

        for (Tag t : expected_tags) {
            assertTrue(dao.insert(t));
        }

        ArrayList<Tag> actual_tags = dao.getBySubstring("Cassandra");

        assertEquals(expected_tags.size(), actual_tags.size());
    }

    @Test
    void getBySubstring_IgnoreCase() {
        ArrayList<Tag> expected_tags = new ArrayList<>();
        expected_tags.add(dao.create("Lisa Simpson"));
        expected_tags.add(dao.create("Maggie Simpson"));

        Tag additional = dao.create("Rigby");

        assertTrue(dao.insert(additional));

        for (Tag t : expected_tags) {
            assertTrue(dao.insert(t));
        }

        ArrayList<Tag> actual_tags = dao.getBySubstring("simpson");

        assertEquals(expected_tags.size(), actual_tags.size());
    }

    @Test
    void getBySubstring_Multiword() {
        ArrayList<Tag> expected_tags = new ArrayList<>();
        expected_tags.add(dao.create("Cass Cain's favorite foods"));
        expected_tags.add(dao.create("Cass Cain's life history"));

        Tag additional = dao.create("League of Assassins");

        assertTrue(dao.insert(additional));

        for (Tag t : expected_tags) {
            assertTrue(dao.insert(t));
        }

        ArrayList<Tag> actual_tags = dao.getBySubstring("Cass Cain");

        assertEquals(expected_tags.size(), actual_tags.size());
    }

    @Test
    void getBySubstring_NoMatches() {
        ArrayList<Tag> tags = new ArrayList<>();
        tags.add(dao.create("Sarah Jane Smith"));
        tags.add(dao.create("Rose Tyler"));
        tags.add(dao.create("Martha Jones"));

        for (Tag t : tags) {
            assertTrue(dao.insert(t));
        }

        ArrayList<Tag> actual_tags = dao.getBySubstring("adjklfdjfjk");

        assertEquals(0, actual_tags.size());
    }

    @Test
    void getBySubstring_getAll() {
        ArrayList<Tag> expected_tags = new ArrayList<>();
        expected_tags.add(dao.create("Cleopatra"));
        expected_tags.add(dao.create("Abraham Lincoln"));
        expected_tags.add(dao.create("JFK"));

        for (Tag t : expected_tags) {
            assertTrue(dao.insert(t));
        }

        ArrayList<Tag> actual_tags = dao.getBySubstring("");

        assertEquals(expected_tags.size(), actual_tags.size());
    }

    @Test
    void testAddTagCategoryRelationship() {
        String text = "Magical Objects";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);

        String text2 = "Mjolnir";
        Tag child_tag = dao.create(text2);
        boolean success2 = dao.insert(child_tag);
        assertTrue(success2);

        boolean success3 = dao.addTagCategoryRelationship(child_tag.getId(), tag.getId());
        assertTrue(success3);
    }

    @Test
    void testAddTagCategoryRelationship_ParentDNE() {
        String text2 = "Vulcan";
        Tag child_tag = dao.create(text2);
        boolean success2 = dao.insert(child_tag);
        assertTrue(success2);

        boolean success3 = dao.addTagCategoryRelationship(child_tag.getId(), -1);
        assertFalse(success3);
    }

    @Test
    void testAddTagCategoryRelationship_ChildDNE() {
        String text = "Bikini Bottom Residents";
        Tag tag = dao.create(text);
        boolean success = dao.insert(tag);
        assertTrue(success);

        boolean success2 = dao.addTagCategoryRelationship(-1, tag.getId());
        assertFalse(success2);
    }

    @Test
    void testGetByParentIdValid() {
        String text = "Planets";
        Tag tag = dao.create(text);
        tag.setCategoryStatus(true);
        boolean success = dao.insert(tag);
        assertTrue(success);

        String child_text_1 = "Tatooine";
        Tag child_tag_1 = dao.create(child_text_1);
        boolean success2 = dao.insert(child_tag_1);
        assertTrue(success2);

        String child_text_2 = "Alderaan";
        Tag child_tag_2 = dao.create(child_text_2);
        boolean success3 = dao.insert(child_tag_2);
        assertTrue(success3);
        
        assertTrue(dao.addTagCategoryRelationship(child_tag_1.getId(), tag.getId()));
        assertTrue(dao.addTagCategoryRelationship(child_tag_2.getId(), tag.getId()));

        ArrayList<Tag> actual_tags = dao.getByParentId(tag.getId());
        assertNotNull(actual_tags);
        assertEquals(2, actual_tags.size());
    }

    @Test
    void testGetByParentIdDNE() {
        ArrayList<Tag> actual_tags = dao.getByParentId(-1);
        assertNotNull(actual_tags);
        assertEquals(0, actual_tags.size());
    }

    @Test
    void testAddNoteTagRelationshipValid() {
        UniverseDAO universeDAO = new UniverseDAO();
        ContinuityDAO continuityDAO = new ContinuityDAO();
        NoteDAO noteDAO = new NoteDAO();

        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        String tag_text = "Iron Man";
        Tag tag = dao.create(tag_text);
        assertTrue(dao.insert(tag));

        String note_text = "Iron Man's secret identity is Tony Stark";
        Note note = noteDAO.create(note_text);
        note.setUniverseId(universe.getId());
        note.setContinuityId(continuity.getId());
        assertTrue(noteDAO.insert(note));

        assertTrue(dao.addNoteTagRelationship(note.getId(), tag.getId()));
    }

    @Test
    void testAddNoteTagRelationship_TagDNE() {
        UniverseDAO universeDAO = new UniverseDAO();
        ContinuityDAO continuityDAO = new ContinuityDAO();
        NoteDAO noteDAO = new NoteDAO();

        String universe_name = "Marvel";
        Universe universe = universeDAO.create(universe_name);
        assertTrue(universeDAO.insert(universe));

        String continuity_name = "MCU";
        Continuity continuity = continuityDAO.create(continuity_name, universe.getId());
        assertTrue(continuityDAO.insert(continuity));

        String note_text = "Iron Man's secret identity is Tony Stark";
        Note note = noteDAO.create(note_text);
        note.setUniverseId(universe.getId());
        note.setContinuityId(continuity.getId());
        assertTrue(noteDAO.insert(note));

        assertFalse(dao.addNoteTagRelationship(note.getId(), -1));
    }

    @Test
    void testAddNoteTagRelationship_NoteDNE() {
        Tag tag = dao.create("tag_text");
        assertTrue(dao.insert(tag));
        assertFalse(dao.addNoteTagRelationship(-1, tag.getId()));
    }
}
