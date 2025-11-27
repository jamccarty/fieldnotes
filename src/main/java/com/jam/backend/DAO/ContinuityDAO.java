package com.jam.backend.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.jam.backend.Entities.Continuity;
import com.jam.backend.Entities.ContinuityFactory;
import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Util.ConnectionUtil;

public class ContinuityDAO extends CategoricalDAO<Continuity> implements ChildDAO<Continuity>{

    public ContinuityDAO() {
        super(new ContinuityFactory(), Continuity.class, "Universes", "parent_id IS NOT NULL", new String[] {"obj_text", "parent_id"});
    }

    @Override
    protected Continuity mapFromResultSet(ResultSet rs) throws SQLException {
        Continuity continuity = this.factory.create(rs.getString("obj_text"));
        continuity.setId(rs.getInt("id"));
        continuity.setParentId(rs.getInt("parent_id"));
        return continuity;
    }

    @Override
    protected PreparedStatement prepStatement(Connection connection, String sql, Continuity instance) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, instance.getText());
        ps.setInt(2, instance.getParentId());
        ps.setInt(3, instance.getId());
        return ps;
    }

    @Override
    protected PreparedStatement prepStatement(Connection connection, String sql, Continuity instance, int id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, instance.getText());
        ps.setInt(2, instance.getParentId());
        ps.setInt(3, id);
        return ps;
    }

    @Override
    protected PreparedStatement prepStatementWithGeneratedKeys(Connection connection, String sql, Continuity instance) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, instance.getText());
        ps.setInt(2, instance.getParentId());
        return ps;
    }

    @Override
    protected void checkValidData(Continuity instance) throws BadDataException {
        super.checkValidData(instance);
        if (instance.getParentId() == null) {
            throw new BadDataException("parent id cannot be null");
        }
    }

    public Continuity create(String text, int parent_id) {
        Continuity continuity = factory.create(text);
        continuity.setParentId(parent_id);
        return continuity;
    }

    /**
     * get all continuities with specified parent_id
     * @param parent_id
     * @return ArrayList<Continuity>
     */
    @Override
    public ArrayList<Continuity> getByParentId(int parent_id) {
        return getByParentId(parent_id, false);
    }

    /**
     * get all continuities with specified parent_id
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return ArrayList<Continuity>
     */
    @Override
    public ArrayList<Continuity> getByParentId(int parent_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        ArrayList<Continuity> continuities = null;
        try {
            String sql = "SELECT * FROM " + this.TABLE_NAME +
                    " WHERE parent_id = ?;";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, parent_id);

                try (ResultSet rs = ps.executeQuery()) {
                    continuities = new ArrayList<>();
                
                    while (rs.next()) {
                        Continuity continuity = mapFromResultSet(rs);
                        continuities.add(continuity);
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
        return continuities;
    }

    /**
     * get Continuity with specified id and parent_id
     * @param id
     * @param parent_id
     * @return Continuity instance
     */
    public Continuity getById(int id, int parent_id) {
        return getById(id, parent_id, false);
    }

    /**
     * get Continuity with specified id and parent_id
     * @param id
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return Continuity instance
     */
    public Continuity getById(int id, int parent_id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        Continuity continuity = null;
        try {
            String sql = "SELECT * FROM " + this.TABLE_NAME +
                    " WHERE id = ? AND parent_id = ?";

            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, id);
                ps.setInt(2, parent_id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        continuity = mapFromResultSet(rs);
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
        return continuity;
    }

    /**
     * gets Continuity instance with specified text and parent_id
     * @param text
     * @param parent_id
     * @return Continuity instance
     */
    public Continuity getByText(int parent_id, String text) {
        return getByText(parent_id, text, false);
    }

    /**
     * gets Continuity instance with specified text and parent_id
     * @param text
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return Continuity instance
     */
    public Continuity getByText(int parent_id, String text, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        Continuity continuity = null;

        try {
            String sql = "SELECT * FROM " + this.TABLE_NAME +
                    " WHERE obj_text = ? AND parent_id = ?;";
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, text);
                ps.setInt(2, parent_id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        continuity = mapFromResultSet(rs);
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
        return continuity;
    }

    /**
     * gets Continuity instance with specified text and parent_id
     * @param substring
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return Continuity instance
     */
    public ArrayList<Continuity> getBySubstring(int parent_id, String substring) {
        return getBySubstring(parent_id, substring, 5, false);
    }

    /**
     * gets Continuity instance with specified text and parent_id
     * @param substring
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return Continuity instance
     */
    public ArrayList<Continuity> getBySubstring(int parent_id, String substring, boolean closeConnection) {
        return getBySubstring(parent_id, substring, 5, closeConnection);
    }


    /**
     * gets Continuity instance with specified text and parent_id
     * @param substring
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return Continuity instance
     */
    public ArrayList<Continuity> getBySubstring(int parent_id, String substring, int limit) {
        return getBySubstring(parent_id, substring, limit, false);
    }

    /**
     * gets Continuity instance with specified text and parent_id
     * @param substring
     * @param parent_id
     * @param closeConnection whether or not to close connection after transaction
     * @return Continuity instance
     */
    public ArrayList<Continuity> getBySubstring(int parent_id, String substring, int limit, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        ArrayList<Continuity> continuities = null;
        PreparedStatement ps = null;
        try {
            String sql;

            if (substring.equals("")) {
                sql = "SELECT * FROM " + this.TABLE_NAME + " WHERE parent_id = ? LIMIT ?;";

                ps = connection.prepareStatement(sql);
                ps.setInt(1, parent_id);
                ps.setInt(2, limit);
            } else {
                sql = "SELECT * FROM " + this.TABLE_NAME +
                    " WHERE obj_text LIKE ? COLLATE NOCASE AND parent_id = ? LIMIT ?;";
                
                ps = connection.prepareStatement(sql);
                ps.setString(1, "%" + substring + "%");
                ps.setInt(2, parent_id);
                ps.setInt(3, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                continuities = new ArrayList<>();
                
                while (rs.next()) {
                    Continuity continuity = mapFromResultSet(rs);
                    continuities.add(continuity);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (ps != null) {
                    if (!ps.isClosed()) {
                        ps.close();
                    }
                }
                if (!connection.isClosed() && closeConnection) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
        return continuities;
    }
}
