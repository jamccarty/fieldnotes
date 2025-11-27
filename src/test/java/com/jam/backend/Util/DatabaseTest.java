package com.jam.backend.Util;

import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

public class DatabaseTest {
    public static final String DB_FILENAME = "./h2/test.db";
    public static final String DB_SETUP = "./h2/setup.txt";
    public static DatabaseUtil db_util = new DatabaseUtil();

    @Test
    public void createDatabase() {
        try {
            System.out.println("\ncreateDatabase test....");
            int creation_result = db_util.createDatabase(DB_FILENAME, DB_SETUP);
            assertTrue(creation_result > 0);
        } catch (Exception e) {
            e.printStackTrace();
            fail("createDatabase failed due to exception " + e);
        }
    }

    @Test
    public void createThenDeleteDatabase() {
        try {
            int creation_result = db_util.createDatabase(DB_FILENAME, DB_SETUP);
            System.out.println("\ndeleteDatabase test....");
            int deletion_result = db_util.deleteDatabase(DB_FILENAME);
            assertEquals(1, deletion_result);
        } catch (Exception e) {
            e.printStackTrace();
            fail("createThenDeleteDatabase failed due to " + e);
        }
    }

    @Test
    public void deleteDatabaseWithoutCreating() {
        int deletion_result = db_util.deleteDatabase(DB_FILENAME);
        assertEquals(1, deletion_result);
    }

    @Test
    public void createDatabaseTwice() {
        try {
            int creation_result = db_util.createDatabase(DB_FILENAME, DB_SETUP);
            assertTrue(creation_result > 0);

            int creation_result2 = db_util.createDatabase(DB_FILENAME, DB_FILENAME);
            assertTrue(creation_result2 > 0);
        } catch (Exception e) {
            e.printStackTrace();
            fail(e);
        }
    }
}