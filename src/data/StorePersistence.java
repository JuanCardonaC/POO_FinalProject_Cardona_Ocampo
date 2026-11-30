package data;

import domain.Store;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Handles binary serialization persistence of the Store object graph. */
public class StorePersistence {
    public static final String DEFAULT_PATH = "storage/store.ser";

    /** Saves the complete Store state atomically using a temporary file before replacing the target. */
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
        Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /** Loads a previously serialized Store from disk, or returns null if the file does not exist. */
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
