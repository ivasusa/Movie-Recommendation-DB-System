package sistem;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DB.getInstance().getConnection()) {
            if (conn == null || conn.isClosed()) {
                System.err.println("Konekcija nije uspela!");
                return;
            }

            DatabaseMetaData meta = conn.getMetaData();

            try (ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    System.out.println("====================================");
                    System.out.println("Tabela: " + tableName);
                    System.out.println("====================================");

                    try (ResultSet columns = meta.getColumns(null, null, tableName, "%")) {
                        System.out.println("Kolone:");
                        while (columns.next()) {
                            String columnName = columns.getString("COLUMN_NAME");
                            String typeName = columns.getString("TYPE_NAME");
                            int size = columns.getInt("COLUMN_SIZE");
                            System.out.println("  - " + columnName + " (" + typeName + ", size=" + size + ")");
                        }
                        System.out.println();
                    }

                    try (Statement stmt = conn.createStatement();
                         ResultSet data = stmt.executeQuery("SELECT * FROM " + tableName)) {

                        ResultSetMetaData rsMeta = data.getMetaData();
                        int columnCount = rsMeta.getColumnCount();

                        System.out.println("Podaci:");
                        boolean imaPodataka = false;
                        while (data.next()) {
                            imaPodataka = true;
                            for (int i = 1; i <= columnCount; i++) {
                                String columnName = rsMeta.getColumnName(i);
                                Object value = data.getObject(i);
                                System.out.print(columnName + "=" + value + (i < columnCount ? ", " : ""));
                            }
                            System.out.println();
                        }

                        if (!imaPodataka) {
                            System.out.println("  (nema podataka u tabeli)");
                        }

                        System.out.println();
                    } catch (SQLException e) {
                        System.err.println("Greška pri čitanju podataka iz tabele " + tableName + ": " + e.getMessage());
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
