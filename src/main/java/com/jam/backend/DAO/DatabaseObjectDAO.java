package com.jam.backend.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.jam.backend.Entities.DatabaseObject;
import com.jam.backend.Entities.DatabaseObjectFactory;
import com.jam.backend.Exceptions.BadDataException;
import com.jam.backend.Exceptions.DQLException;
import com.jam.backend.Util.ConnectionUtil;

public abstract class DatabaseObjectDAO<T extends DatabaseObject> {
    protected final DatabaseObjectFactory<T> factory;
    protected final Class<T> type;
    protected final String TABLE_NAME;
    protected final String[] NON_PK_COLUMNS;

    protected final String NON_PK_COLUMN_FILTER;

    protected DatabaseObjectDAO(DatabaseObjectFactory<T> factory, Class<T> type, String table_name, String non_pk_column_filter, String[] non_pk_columns) {
        this.factory = factory;
        this.type = type;
        this.TABLE_NAME = table_name;
        this.NON_PK_COLUMN_FILTER = non_pk_column_filter;
        this.NON_PK_COLUMNS = non_pk_columns;
    }

    /**
     * @param rs
     * @return
     * @throws SQLException
     */
    protected T mapFromResultSet(ResultSet rs) throws SQLException {
        // String text = rs.getString("text");
        // int id = rs.getInt("id");

        // T instance = this.factory.create(text);
        // instance.setId(id);
        // return instance;
        return null;
    }

    /**
     * @param connection
     * @param sql
     * @param instance
     * @return
     * @throws SQLException
     */
    protected PreparedStatement prepStatement(Connection connection, String sql, T instance) throws SQLException{
        return null;
    }

    /**
     * @param connection
     * @param sql
     * @param instance
     * @return
     * @throws SQLException
     */
    protected PreparedStatement prepStatement(Connection connection, String sql, T instance, int id) throws SQLException{
        return null;
    }

    /**
     * @param connection
     * @param sql
     * @param instance
     * @return
     * @throws SQLException
     */
    protected PreparedStatement prepStatementWithGeneratedKeys(Connection connection, String sql, T instance) throws SQLException{
        return null;
    }

    protected void checkValidData(T instance) throws BadDataException {
        if (instance == null) {
            throw new BadDataException("instance is null");
        }
        checkValidData(instance.getText());
    }

    protected void checkValidData(String text) {
        if (text == null) {
            throw new BadDataException("Text cannot be null");
        }
        if (text.equals("")) {
            throw new BadDataException("Text cannot be empty string");
        }
        if (text.contains(";") || text.contains(",")) {
            throw new BadDataException("Malformed text: " + text);
        }
    }

    public T create(String text) {
        return this.factory.create(text);
    }

    /**
     * get Universe by ID
     * @param id id of Universe you wish to get from database
     * @return Universe instance
     * @throws BadDataException if instance text malformed
     */
    public T getById(int id) throws BadDataException{
        return getById(id, false);
    }

    /**
     * get Universe by ID
     * @param id id of Universe you wish to get from database
     * @return Universe instance
     * @throws DQLException
     */
    public T getById(int id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        T instance = null;
        try {
            String sql = "SELECT * FROM " + this.TABLE_NAME +
                    " WHERE id = ?";
            // if (this.NON_PK_COLUMN_FILTER != null) {
            //     sql += " AND " + this.NON_PK_COLUMN_FILTER + ";";
            // }
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()){
                    if (rs.next()) {
                        instance = mapFromResultSet(rs);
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
        return instance;
    }

    /**
     * insert T instance into database
     * @param instance instance to insert
     * @return true if successful
     * @throws BadDataException if instance text malformed
     */
    public boolean insert(T instance) throws BadDataException {
        return insert(instance, false);
    }

    /**
     * insert T instance into database
     * @param instance instance to insert
     * @param closeConnection whether to close connection upon completion
     * @return true if successful
     * @throws BadDataException if instance text is suspicious
     */
    public boolean insert(T instance, boolean closeConnection) throws BadDataException {
        checkValidData(instance);
        Connection connection = ConnectionUtil.getConnection();
        boolean success = false;
        try {
            connection.setAutoCommit(false);
            String sql = "INSERT INTO " + this.TABLE_NAME;
            String valuesString = " (";

            for(int i = 0; i < this.NON_PK_COLUMNS.length; i++) {
                if (i == 0) {
                    sql += " (" + this.NON_PK_COLUMNS[i];
                } else {
                    sql += this.NON_PK_COLUMNS[i];
                }
                if (i == this.NON_PK_COLUMNS.length - 1) {
                    sql += ")";
                    valuesString += " ?);";
                } else {
                    sql += ", ";
                    valuesString += " ?,";
                }
            }
            sql += " " + " VALUES " + valuesString;

            try (PreparedStatement ps = prepStatementWithGeneratedKeys(connection, sql, instance)) {            
                ps.executeUpdate();
                connection.commit();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        instance.setId(id);
                        success = true;
                    }
                }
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
     * @param id id of instance to update
     * @param instance instance with updated values
     * @return true if successfully updated, false if unsuccessful
     * @throws BadDataException if instance text malformed
     */
    public boolean update(int id, T instance) throws BadDataException {
        return update(id, instance, false);
    }

    /**
     * @param id id of instance to update
     * @param instance instance with updated values
     * @param closeConnection whether to close connection after transaction
     * @return true if successfully updated, false if unsuccessful
     * @throws BadDataException if instance text malformed
     */
    public boolean update(int id, T instance, boolean closeConnection) throws BadDataException {
        checkValidData(instance);
        Connection connection = ConnectionUtil.getConnection();
        boolean success = false;
        try {
            connection.setAutoCommit(false);
            String sql = "UPDATE " + this.TABLE_NAME +
                        " SET ";

            for (int i = 0; i < this.NON_PK_COLUMNS.length; i++) {
                if (i == this.NON_PK_COLUMNS.length - 1) {
                    sql += " " + this.NON_PK_COLUMNS[i] + " = ?";
                } else {
                    sql += " " + this.NON_PK_COLUMNS[i] + " = ?,";
                }
            }

            sql += " WHERE id = ?;";

            try (PreparedStatement ps = prepStatement(connection, sql, instance, id)) {
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    success = true;
                }

                connection.commit();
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
     * @param id of entity to delete
     * @return true if transaction completed successfully, false if not

     */
    public boolean delete(int id) {
        return delete(id, false);
    }

    /**
     * @param id of entity to delete
     * @param closeConnection whether to close connection after transaction
     * @return true if transaction completed successfully, false if not
     */
    public boolean delete(int id, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        boolean success = false;
        try {
            connection.setAutoCommit(false);
            String sql = "DELETE FROM " + this.TABLE_NAME +
                        " WHERE id = ?;";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, id);
            
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    success = true;
                }
                connection.commit();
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
}