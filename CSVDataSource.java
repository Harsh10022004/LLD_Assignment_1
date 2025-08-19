import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

public class CSVDataSource implements DataSource {
    private String fileName;

    public CSVDataSource(String fileName) {
        this.fileName = fileName;
    }

    public List<Book> getBooks() {
        List<Book> books = new ArrayList<Book>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String header = reader.readLine();
            if (header == null) return books;

            String[] headerParts = header.split(",");
            HashMap<String, Integer> columnPositions = new HashMap<>();

            for (int i = 0; i < headerParts.length; i++) {
                columnPositions.put(headerParts[i].trim().toLowerCase(), i);
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length > headerParts.length) {
                    int extraCount = parts.length - headerParts.length;
                    String title = parts[0];
                    for (int i = 1; i <= extraCount; i++) {
                        title += "," + parts[i];
                    }
                    String[] fixedParts = new String[headerParts.length];
                    fixedParts[0] = title;
                    for (int i = 1; i < headerParts.length; i++) {
                        fixedParts[i] = parts[i + extraCount];
                    }
                    parts = fixedParts;
                }

                if (parts.length != headerParts.length) continue;

                String title = getColumnValue(parts, columnPositions, "name");
                String author = getColumnValue(parts, columnPositions, "author");
                double rating = parseDoubleSafe(getColumnValue(parts, columnPositions, "user rating"));
                int reviews = parseIntSafe(getColumnValue(parts, columnPositions, "reviews"));
                double price = parseDoubleSafe(getColumnValue(parts, columnPositions, "price"));
                int year = parseIntSafe(getColumnValue(parts, columnPositions, "year"));
                String genre = getColumnValue(parts, columnPositions, "genre");

                books.add(new Book(title, author, rating, reviews, price, year, genre));
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        return books;
    }

    private String getColumnValue(String[] parts, HashMap<String,Integer> columns, String key) {
        Integer idx = columns.get(key);
        if (idx == null || idx >= parts.length) return "";
        return parts[idx];
    }

    private double parseDoubleSafe(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }
}
