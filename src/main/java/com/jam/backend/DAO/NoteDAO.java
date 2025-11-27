package com.jam.backend.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.jam.backend.Entities.Continuity;
import com.jam.backend.Entities.Note;
import com.jam.backend.Entities.NoteFactory;
import com.jam.backend.Util.ConnectionUtil;

/*
CREATE TABLE IF NOT EXISTS Notes (
    id INT PRIMARY KEY,
    obj_text VARCHAR(254) UNIQUE,
    universe_id INT,
    continuity_id INT,
    FOREIGN KEY (universe_id) REFERENCES Universes(id) ON DELETE CASCADE,
    FOREIGN KEY (continuity_id) REFERENCES Continuities(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS NoteTags (
    note_id INT NOT NULL,
    tag_id INT NOT NULL,
    FOREIGN KEY (note_id) REFERENCES Notes(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES Tags(id) ON DELETE CASCADE,
    PRIMARY KEY (note_id, tag_id)
);
*/
public class NoteDAO extends DatabaseObjectDAO<Note> {
    private static final String TAG_CATEGORY_TABLE_NAME = "NoteTags";
    private static final String[] TAG_CATEGORY_COLUMN_NAMES = {"note_id", "tag_id"};

    public NoteDAO() {
        //(DatabaseObjectFactory<T> factory, Class<T> type, String table_name, String non_pk_column_filter, String[] non_pk_columns)
        super(new NoteFactory(), Note.class, "Notes", null, new String[]{"obj_text", "universe_id", "continuity_id"});
    }

    @Override
    protected Note mapFromResultSet(ResultSet rs) throws SQLException {
        Note note = super.mapFromResultSet(rs);
        note.setUniverseId(rs.getInt("universe_id"));
        note.setContinuityId(rs.getInt("continuity_id"));
        return note;
    }

    @Override
    protected PreparedStatement prepStatement(Connection connection, String sql, Note note) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, note.getText());
        ps.setInt(2, note.getUniverseId());
        ps.setInt(3, note.getContinuityId());
        ps.setInt(4, note.getId());
        return ps;
    }

    @Override
    protected PreparedStatement prepStatement(Connection connection, String sql, Note note, int id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, note.getText());
        ps.setInt(2, note.getUniverseId());
        ps.setInt(3, note.getContinuityId());
        ps.setInt(4, id);
        return ps;
    }

    @Override
    protected PreparedStatement prepStatementWithGeneratedKeys(Connection connection, String sql, Note note) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, note.getText());
        ps.setInt(2, note.getUniverseId());
        ps.setInt(3, note.getContinuityId());
        return ps;
    }

    /**
     * get List of Note objects tagged with specified tag_id, universe_id, continuity_id
     * @param tag_id
     * @param universe_id
     * @param continuity_id
     * @return ArrayList<Note>
     */
    public ArrayList<Note> getNotesByTag(int tag_id, int universe_id, int continuity_id) {
        return getNotesByTag(tag_id, universe_id, continuity_id, false);
    }

    /**
     * get List of Note objects tagged with specified tag_id, universe_id, continuity_id
     * @param tag_id
     * @param universe_id
     * @param continuity_id
     * @param closeConnection whether or not to close connection after transaction
     * @return ArrayList<Note>
     */
    public ArrayList<Note> getNotesByTag(int tag_id, int universe_id, int continuity_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        ArrayList<Note> notes = null;
        try {
            String sql = "SELECT Notes.id, Notes.obj_text, Notes.universe_id, Notes.continuity_id" +
                        " FROM Notes JOIN NoteTags" +
                        " ON Notes.id = NoteTags.tag_id" +
                        " WHERE Notes.universe_id = ? AND Notes.continuity_id = ? AND NoteTags.tag_id = ?;";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, universe_id);
                ps.setInt(2, continuity_id);
                ps.setInt(3, tag_id);

                try (ResultSet rs = ps.executeQuery()) {
                    notes = new ArrayList<>();
                    while (rs.next()) {
                        int ret_id = rs.getInt(1);
                        String obj_text = rs.getString(2);
                        int ret_universe_id = rs.getInt(3);
                        int ret_continuity_id = rs.getInt(4);

                        Note note = this.factory.create(obj_text);
                        note.setId(ret_id);
                        note.setUniverseId(ret_universe_id);
                        note.setContinuityId(ret_continuity_id);
                        
                        notes.add(note);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (!connection.isClosed() && closeConnection) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
        return notes;
    }

    /**
     * get List of Note objects whose names contain substring
     * @param substring
     * @param tag_ids
     * @param universe_id
     * @param continuity_id
     * @return ArrayList<Note>
     */
    public ArrayList<Note> getNotesBySubstringAndTags(String substring, int[] tag_ids, int universe_id, int continuity_id) {
        return getNotesBySubstringAndTags(substring, tag_ids, universe_id, continuity_id, false);
    }

    /**
     * get List of Note objects tagged with all tags specified, with
     * specified universe_id and continuity_id, whose texts contain substring
     * @param substring
     * @param tag_ids
     * @param universe_id
     * @param continuity_id
     * @param closeConnection whether or not to close connection after transaction
     * @return ArrayList<Note>
     */
    public ArrayList<Note> getNotesBySubstringAndTags(String substring, int[] tag_ids, int universe_id, int continuity_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        ArrayList<Note> notes = null;
        try {
            String sql = "SELECT Notes.id, Notes.obj_text, Notes.universe_id, Notes.continuity_id" +
                        " FROM Notes JOIN NoteTags" +
                        " ON Notes.id = NoteTags.tag_id" +
                        " WHERE Notes.universe_id = ?";

            if (continuity_id != Continuity.ALL_CONTINUITIES) {
                sql += " AND Notes.continuity_id = ?";
            }
            
            if (!substring.equals("")) {
                sql += " AND Notes.obj_text = ?";
            }
            
            for (int tag_id : tag_ids) {
                sql += " AND NoteTags.tag_id = ?";
            }
            sql += ";";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, universe_id);
                ps.setInt(2, continuity_id);

                int offset = 3;
                if (!substring.equals("")) {
                    ps.setString(3, "%" + substring + "%");
                    offset = 4;
                }

                // set tag ids
                for (int i = 0; i < tag_ids.length; i++) {
                    ps.setInt(i + offset, tag_ids[i]);
                }

                try (ResultSet rs = ps.executeQuery()) {
                    notes = new ArrayList<>();
                    while (rs.next()) {
                        int ret_id = rs.getInt(1);
                        String obj_text = rs.getString(2);
                        int ret_universe_id = rs.getInt(3);
                        int ret_continuity_id = rs.getInt(4);
                        
                        Note note = this.factory.create(obj_text);
                        note.setId(ret_id);
                        note.setUniverseId(ret_universe_id);
                        note.setContinuityId(ret_continuity_id);
                        
                        notes.add(note);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (!connection.isClosed() && closeConnection) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
        return notes;
    }
}