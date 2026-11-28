package data;

import domain.Store;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Handles binary serialization and deserialization of the Store root object.
 */
public class StorePersistence {
    public static final String DEFAULT_PATH = "storage/store.ser";

    /**
     * Saves the complete store state using a temporary file before replacing the target file.
     */
    public static void save(Store store, String path) throws IOException {
        if (store == null) {
            throw new IllegalArgumentException("Store cannot be null.");
        }
        File targetFile = new File(path);
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        File tempFile = new File(path + ".tmp");
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            outputStream.writeObject(store);
        }

        Path sourcePath = tempFile.toPath();
        Path targetPath = targetFile.toPath();
        Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Loads the store from the specified file path, or returns null if the file does not exist.
     */
    public static Store load(String path) throws IOException, ClassNotFoundException {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(file))) {
            return (Store) inputStream.readObject();
        }
    }
}
