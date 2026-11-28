package data;

import domain.Category;
import domain.Movie;
import domain.NewReleaseMovie;
import domain.RegularMovie;
import domain.Store;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Imports movies and their initial copies from a CSV file using Store domain rules.
 */
public class CsvImporter {
    private static final int EXPECTED_COLUMNS = 7;

    /**
     * Reads movies from a CSV file (id,title,releaseYear,durationMinutes,type,categoryId,copies).
     * Invalid rows are appended to the errors list without interrupting the import.
     */
    public static int importMovies(Store store, String path, List<String> errors) throws IOException {
        int importedCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine(); // Skip header row
            if (line == null) {
                return 0;
            }

            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    importSingleRow(store, line);
                    importedCount++;
                } catch (IllegalArgumentException | IllegalStateException exception) {
                    errors.add("Line " + lineNumber + ": " + exception.getMessage());
                }
            }
        }
        return importedCount;
    }

    private static void importSingleRow(Store store, String line) {
        ArrayList<String> columns = parseCsvLine(line);
        if (columns.size() != EXPECTED_COLUMNS) {
            throw new IllegalArgumentException(
                    "Expected " + EXPECTED_COLUMNS + " columns but found " + columns.size() + ".");
        }

        String id = columns.get(0).trim();
        String title = columns.get(1).trim();
        int releaseYear = parseInteger(columns.get(2).trim(), "releaseYear");
        int durationMinutes = parseInteger(columns.get(3).trim(), "durationMinutes");
        String type = columns.get(4).trim().toUpperCase();
        String categoryId = columns.get(5).trim();
        int copyCount = parseInteger(columns.get(6).trim(), "copies");

        if (copyCount < 0) {
            throw new IllegalArgumentException("Copies cannot be negative.");
        }

        Category category = store.findCategoryById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found: " + categoryId);
        }

        Movie movie;
        if ("NEW_RELEASE".equals(type)) {
            movie = new NewReleaseMovie(id, title, releaseYear, durationMinutes, category);
        } else if ("REGULAR".equals(type)) {
            movie = new RegularMovie(id, title, releaseYear, durationMinutes, category);
        } else {
            throw new IllegalArgumentException("Invalid movie type (expected NEW_RELEASE or REGULAR): " + type);
        }

        store.registerMovie(movie);
        for (int copyNumber = 1; copyNumber <= copyCount; copyNumber++) {
            movie.addCopy(movie.getId() + "-C" + copyNumber);
        }
    }

    private static int parseInteger(String text, String fieldName) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid integer for " + fieldName + ": " + text);
        }
    }

    private static ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char currentChar = line.charAt(index);
            if (insideQuotes) {
                if (currentChar == '"') {
                    if (index + 1 < line.length() && line.charAt(index + 1) == '"') {
                        currentField.append('"');
                        index++;
                    } else {
                        insideQuotes = false;
                    }
                } else {
                    currentField.append(currentChar);
                }
            } else if (currentChar == '"') {
                insideQuotes = true;
            } else if (currentChar == ',') {
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(currentChar);
            }
        }
        fields.add(currentField.toString());
        return fields;
    }
}
