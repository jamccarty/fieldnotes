package com.jam.backend.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.jam.backend.Entities.DatabaseObject;
import com.jam.backend.Entities.DatabaseObjectFactory;
import com.jam.backend.Util.ConnectionUtil;

public abstract class CategoricalDAO<T extends DatabaseObject> extends DatabaseObjectDAO<T>{
    
    protected CategoricalDAO(DatabaseObjectFactory<T> factory, Class<T> type, String table_name, String non_pk_column_filter, String[] non_pk_columns) {
        super(factory, type, table_name, non_pk_column_filter, non_pk_columns);
    }

    /**
     * get ArrayList of all entities whose texts contain substring
     * @param substring
     * @return ArrayList<T> of max size 5
     */
    public ArrayList<T> getBySubstring(String substring) {
        return getBySubstring(substring, 5, false);
    }

    

    /**
     * get ArrayList of all entities whose texts contain substring
     * @param substring
     * @param limit max length of returned arraylist
     * @param closeConnection whether to close connection after transaction
     * @return ArrayList<T> of max size 5
     */
    public ArrayList<T> getBySubstring(String substring, boolean closeConnection) {
        return getBySubstring(substring, 5, closeConnection);
    }

        /**
     * get ArrayList of all entities whose texts contain substring
     * @param substring
     * @param limit max length of returned arraylist
     * @param closeConnection whether to close connection after transaction
     * @return ArrayList<T>
     */
    public ArrayList<T> getBySubstring(String substring, int limit) {
        return getBySubstring(substring, limit, false);
    }
    
    /**
     * get ArrayList of all entities whose texts contain substring
     * @param substring
     * @param limit max length of returned arraylist
     * @param closeConnection whether to close connection after transaction
     * @return ArrayList<T>
     */
    public ArrayList<T> getBySubstring(String substring, int limit, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        ArrayList<T> instances = null;
        PreparedStatement ps = null;
        try {
            String sql;

            if (substring.equals("")) {
                sql = "SELECT * FROM " + this.TABLE_NAME;

                if (this.NON_PK_COLUMN_FILTER != null) {
                    sql += " WHERE " + this.NON_PK_COLUMN_FILTER;
                }

                sql += " LIMIT ?;";

                ps = connection.prepareStatement(sql);
                ps.setInt(1, limit);
            } else {
                sql = "SELECT * FROM " + this.TABLE_NAME +
                    " WHERE obj_text LIKE ? COLLATE NOCASE";

                if (this.NON_PK_COLUMN_FILTER != null) {
                    sql += " AND " + this.NON_PK_COLUMN_FILTER;
                }

                sql += " LIMIT ?;";
                
                ps = connection.prepareStatement(sql);
                ps.setString(1, "%" + substring + "%");
                ps.setInt(2, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                instances = new ArrayList<>();
                
                while (rs.next()) {
                    T instance = mapFromResultSet(rs);
                    instances.add(instance);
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
        return instances;
    }

    /**
     * get T instance whose text matches text
     * @param text
     * @return T instance
     */
    public T getByText(String text) {
        return getByText(text, false);
    }

    /**
     * get T instance whose text matches text
     * @param text
     * @param closeConnection whether to close connection after transaction
     * @return T instance
     */
    public T getByText(String text, boolean closeConnection) {
        Connection connection = ConnectionUtil.getConnection();
        T instance = null;
        try {
            String sql = "SELECT * FROM " + TABLE_NAME +
                    " WHERE obj_text = ?;";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, text);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                instance = mapFromResultSet(rs);
                
                connection.close();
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
}
