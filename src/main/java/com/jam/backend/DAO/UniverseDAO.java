package com.jam.backend.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import com.jam.backend.Entities.Universe;
import com.jam.backend.Entities.UniverseFactory;

/*
CREATE TABLE IF NOT EXISTS Universes (
    id INT PRIMARY KEY,
    name VARCHAR(100) UNIQUE,
    parent_universe_id INT,
    FOREIGN KEY (parent_universe_id) REFERENCES Universes(id) ON DELETE CASCADE
);
 */
public class UniverseDAO extends CategoricalDAO<Universe> {

    public UniverseDAO() {
        super(new UniverseFactory(), Universe.class, "Universes", "parent_id IS NULL", new String[] {"obj_text", "parent_id"});
    }

    @Override
    protected Universe mapFromResultSet(ResultSet rs) throws SQLException {
        Universe universe = this.factory.create(rs.getString("obj_text"));
        universe.setId(rs.getInt("id"));
        return universe;
    }

    @Override
    protected PreparedStatement prepStatement(Connection connection, String sql, Universe instance) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, instance.getText());
        ps.setNull(2, Types.INTEGER);
        ps.setInt(3, instance.getId());
        return ps;
    }

    @Override
    protected PreparedStatement prepStatement(Connection connection, String sql, Universe instance, int id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, instance.getText());
        ps.setNull(2, Types.INTEGER);
        ps.setInt(3, id);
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
    protected PreparedStatement prepStatementWithGeneratedKeys(Connection connection, String sql, Universe instance) throws SQLException{
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, instance.getText());
        ps.setNull(2, Types.INTEGER);
        return ps;
    }
}