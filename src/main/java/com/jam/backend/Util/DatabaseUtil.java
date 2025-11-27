package com.jam.backend.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

import com.jam.backend.Entities.DatabaseObject;
import com.jam.backend.Entities.Note;
import com.jam.backend.Entities.Tag;
import com.jam.backend.Entities.Universe;
import com.jam.backend.Exceptions.NoReturnKeyException;
import com.jam.backend.Exceptions.NoSuchEntityException;

public class DatabaseUtil {
    private final static Set<String> TABLE_NAMES_SET = new HashSet<>();
    private static Set<String> noteTags_keys = new HashSet<>();
    private static Set<String> tagCategories_keys = new HashSet<>();

    public static final int FAILURE_SQLEXCEPTION = -1;
    public static final int FAILURE_IO_EXCEPTION = -2;
    public static final int FAILURE_EXCEPTION = -3;
    public static final int FAILURE_DID_NOT_EXIST = -4;
    public static final int FAILURE_NULLPOINTEREXCEPTION = -5;

    private static HashMap<String, Function<String, DatabaseObject>> table_entities = new HashMap<>();

    // do something to make this contain all the entity tables and their corresponding classes
    public final HashMap<Class<?>, String> TABLE_MAP = new HashMap<>();
    
    public int deleteDatabase(String db_filename) {
        try (Connection conn = ConnectionUtil.getConnection(db_filename);) {
            // Path path = Path.of(db_filename);
            for (String table_name : TABLE_NAMES_SET) {
                String sql = "DROP TABLE IF EXISTS " + table_name + "; ";
                PreparedStatement ps1 = conn.prepareStatement(sql);
                ps1.executeUpdate();
            }
            // Files.deleteIfExists(path);
            return 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void parseForSpecialKeys(String sql, String special_table_name, Set<String> pk_names) {
        if (sql.contains(special_table_name)) {
            String[] lines = sql.split("[\n\t]+");
            if (lines.length <= 1) {
                return;
            }
            for (int i = 1; i < lines.length; i++) {
                // lines[i] = lines[i].replace(" +", " ");
                lines[i] = lines[i].replace("  ", "");
                if (lines[i].length() == 0) {
                    //do nothing
                } else if (lines[i].contains("PRIMARY KEY")) {
                    String pk = lines[i].replaceAll("PRIMARY KEY ", "");
                    pk_names.add(pk);
                } else if (!lines[i].contains("FOREIGN KEY")
                        && !lines[i].contains("CREATE")
                        && !lines[i].contains(")")) {
                    String[] words = lines[i].split(" ");
                    pk_names.add(words[0]);
                }
            }
        }
    }

    /**
     * rewrite this so it throws
     * @param setup_filename
     * @return
     */
    private String[] parseSetup(String setup_filename) throws IOException {
        Path filepath = Path.of(setup_filename);
        String content = Files.readString(filepath);
        String[] get_tablenames = content.split("CREATE TABLE ");
        for (String get_tablename : get_tablenames) {
            if (get_tablename.length() == 0) {
                continue;
            }
            get_tablename = get_tablename.replace("IF NOT EXISTS ", "");
            String table_name = get_tablename.split(" ")[0];
            TABLE_NAMES_SET.add(table_name);
            if (table_name.equals("Notes")) {
                this.TABLE_MAP.put(Note.class, table_name);
            } else if (table_name.equals("Tags")) {
                this.TABLE_MAP.put(Tag.class, table_name);
            } else if (table_name.equals("Universes")) {
                this.TABLE_MAP.put(Universe.class, table_name);
            }
        }
        String[] sqls = content.split(";");
            
        for (int i = 0; i < sqls.length; i++) {
            parseForSpecialKeys(sqls[i], "NoteTags", noteTags_keys);
            parseForSpecialKeys(sqls[i], "TagCategories", tagCategories_keys);
            sqls[i] = sqls[i].replaceAll("\\s+", " ") + "; ";
        }
        // System.out.println("---\nnoteTags_keys:");
        // noteTags_keys.forEach(key -> System.out.println(key));
        // System.out.println("---\ntagCategories_keys:");
        // tagCategories_keys.forEach(key -> System.out.println(key));
        // System.out.println("---\ntable_names:");
        // table_names.forEach(name -> System.out.println(name));
        return sqls;
    }


    public int createDatabase(String db_filename, String setup_filename) throws IOException {
        String[] sqls = parseSetup(setup_filename);
        try(Connection conn = ConnectionUtil.getConnection(db_filename);){
            Statement stmt = conn.createStatement();
            for (String sql : sqls) {
                stmt.addBatch(sql);
                // System.out.println("--\n" + sql + "\n\n");
            }
            int[] updateCounts = stmt.executeBatch();
            return updateCounts.length;
        } catch (SQLException e) {
            e.printStackTrace();
            return FAILURE_EXCEPTION;
        }
    }

    private static void prepareStatement(PreparedStatement ps, Object[] objects) throws SQLException {
        for (int i = 0; i < objects.length; i++) {
            if (objects[i] instanceof Integer) {
                int value = (Integer)objects[i];
                ps.setInt(i+1, value);
            } else if (objects[i] instanceof Boolean) {
                boolean value = (Boolean)objects[i];
                ps.setBoolean(i+1, value);
            } else if (objects[i] instanceof String) {
                String value = (String)objects[i];
                ps.setString(i+1, value);
            }
        }
    }

    /**
     * @param sql the SQL code to run, complete with ? for missing values
     * @param objects the array of values, casted as Objects
     * @return number of rows affected by update, or negative on failure
     */
    public int updateSQL(String sql, Object[] objects) throws NoSuchEntityException {
        // use obj.getClass() to determine which bits go where
        try (Connection conn = ConnectionUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            
            prepareStatement(ps, objects);
            int rows_returned = ps.executeUpdate();
            if (rows_returned > 0) {
                return rows_returned;
            } else {
                throw new NoSuchEntityException(sql);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return FAILURE_SQLEXCEPTION;
        }
    }

    /**
     * @param sql the SQL code to run, complete with ? for missing values
     * @param objects the array of values, casted as Objects
     * @return ArrayList<Object[]> where each Object[] represents a row
     * returned by the SELECT query
     */
    public ArrayList<Object[]> selectSQL(String sql, Object[] objects) throws NoSuchEntityException {
        try (Connection conn = ConnectionUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            prepareStatement(ps, objects);

            ResultSet rs = ps.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();
            ArrayList<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] return_values = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    return_values[i] = rs.getObject(i+1);
                }
                rows.add(return_values);
            }
            if (rows.size() == 0) {
                throw new NoSuchEntityException(sql);
            }
            return rows;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } catch (NullPointerException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * @param sql the SQL code to run, complete with ? for missing values
     * @param objects the array of values, casted as Objects
     * @return negative on failure, OR primary key of inserted item
     *                              (unless multi-relationship table, then just returns
     *                              one of the ids)
     */
    public int insertSQL(String sql, Object[] objects) throws NoReturnKeyException {
        try (Connection conn = ConnectionUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            prepareStatement(ps, objects);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("Inserted row ID: " + id);
                    return id;
                } else {
                    throw new NoReturnKeyException(sql);
                }
            } catch (Exception e) {
                e.printStackTrace();
                return FAILURE_EXCEPTION;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return FAILURE_SQLEXCEPTION;
        }
    }
}
