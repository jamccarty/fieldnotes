package com.jam.backend.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.jam.backend.Entities.Tag;
import com.jam.backend.Entities.TagFactory;
import com.jam.backend.Util.ConnectionUtil;

/*
CREATE TABLE IF NOT EXISTS Tags (
    id INT PRIMARY KEY,
    name VARCHAR(100) UNIQUE,
    is_category BIT NOT NULL,
    menu_level INT NOT NULL
);

CREATE TABLE IF NOT EXISTS TagCategories (
    tag_id INT NOT NULL,
    category_id INT NOT NULL,
    FOREIGN KEY (tag_id) REFERENCES Tags(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES Tags(id) ON DELETE CASCADE,
    PRIMARY KEY (tag_id, category_id)
);
 */

public class TagDAO extends CategoricalDAO<Tag> implements ChildDAO {
    private static final String TAG_CATEGORY_TABLE_NAME = "TagCategories";
    private static final String[] TAG_CATEGORY_COLUMN_NAMES = {"tag_id", "category_id"};

    public TagDAO() {
        super(new TagFactory(), Tag.class, "Tags", null, new String[] {"obj_text", "is_category", "menu_level"});
    }

    @Override
    public Tag mapFromResultSet(ResultSet rs) throws SQLException {

        Tag tag = this.factory.create(rs.getString("obj_text"));
        tag.setId(rs.getInt("id"));
        tag.setCategoryStatus(rs.getBoolean("is_category"));
        tag.setMenuLevel(rs.getInt("menu_level"));

        return tag;
    }

    @Override
    public PreparedStatement prepStatement(Connection connection, String sql, Tag instance) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, instance.getText());
        ps.setBoolean(2, instance.getCategoryStatus());
        ps.setInt(3, instance.getMenuLevel());
        ps.setInt(4, instance.getId());
        return ps;
    }

    @Override
    public PreparedStatement prepStatement(Connection connection, String sql, Tag instance, int id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, instance.getText());
        ps.setBoolean(2, instance.getCategoryStatus());
        ps.setInt(3, instance.getMenuLevel());
        ps.setInt(4, id);
        return ps;
    }

    /**
     * @param connection
     * @param sql
     * @param instance
     * @return
     * @throws SQLException
     */
    @Override
    protected PreparedStatement prepStatementWithGeneratedKeys(Connection connection, String sql, Tag instance) throws SQLException{
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, instance.getText());
        ps.setBoolean(2, instance.getCategoryStatus());
        ps.setInt(3, instance.getMenuLevel());
        return ps;
    }

    /**
     * get all tags with specified parent_tag_id
     * @param parent_tag_id
     * @return ArrayList<Tag>
     */
    @Override
    public ArrayList<Tag> getByParentId(int parent_tag_id) {
        return getByParentId(parent_tag_id, false);
    }

    /**
     * get all tags with specified parent_tag_id
     * @param parent_tag_id
     * @param closeConnection whether to close connection after transaction
     * @return ArrayList<Tag>
     */
    @Override
    public ArrayList<Tag> getByParentId(int parent_tag_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        ArrayList<Tag> child_tags = null;
        try {
            String sql = "SELECT Tags.id, Tags.obj_text, Tags.is_category, Tags.menu_level" +
                        " FROM Tags JOIN TagCategories" +
                        " ON Tags.id = TagCategories.tag_id" +
                        " WHERE TagCategories.category_id = ?;";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, parent_tag_id);
            
                try (ResultSet rs = ps.executeQuery()) {
                    child_tags = new ArrayList<>();
                    while (rs.next()) {
                        int child_id = rs.getInt(1);
                        String child_name = rs.getString(2);
                        boolean is_category = rs.getBoolean(3);
                        int menu_level = rs.getInt(4);

                        Tag parent = this.factory.create(child_name);
                        parent.setId(child_id);
                        parent.setCategoryStatus(is_category);
                        parent.setMenuLevel(menu_level);

                        child_tags.add(parent);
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
        return child_tags;
    }

    /**
     * add note tag relationship
     * @param tag_id
     * @param note_id
     * @return true if transaction successful
     */
    public boolean addNoteTagRelationship(int note_id, int tag_id) {
        return addNoteTagRelationship(note_id, tag_id, false);
    }

    /**
     * add note tag relationship
     * @param tag_id
     * @param note_id
     * @param closeConnection whether to close connection after transaction
     * @return true if transaction successful
     */
    public boolean addNoteTagRelationship(int note_id, int tag_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        boolean success = false;
        try {
            connection.setAutoCommit(false);

            String sql = "INSERT INTO NoteTags (note_id, tag_id) VALUES (?, ?);";
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, note_id);
                ps.setInt(2, tag_id);
                ps.executeUpdate();
                connection.commit();
                success = true;
            }

        } catch (SQLException e) {
            try {
                if (!connection.isClosed()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
                
        } finally {
            try {
                if (!connection.isClosed() && closeConnection) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
        return success;
    }

    /**
     * add tag parent-category-tag relationship
     * @param tag_id
     * @param category_id
     * @return true if transaction completes successfully
     */
    public boolean addTagCategoryRelationship(int tag_id, int category_id) {
        return addTagCategoryRelationship(tag_id, category_id, false);
    }

    /**
     * add tag parent-category-tag relationship
     * @param tag_id
     * @param category_id
     * @param closeConnection whether or not to close connection after transaction
     * @return true if transaction completes successfully
     */
    public boolean addTagCategoryRelationship(int tag_id, int category_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        boolean success = false;
        try {
            connection.setAutoCommit(false);

            String sql = "INSERT INTO TagCategories (tag_id, category_id) VALUES (?, ?);";
            PreparedStatement ps = connection.prepareStatement(sql);
            
            ps.setInt(1, tag_id);
            ps.setInt(2, category_id);
            ps.executeUpdate();
            
            connection.commit();
            success = true;
        } catch (SQLException e) {
            try {
                if (!connection.isClosed()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
                
        } finally {
            try {
                if (!connection.isClosed() && closeConnection) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
        return success;
    }
}
