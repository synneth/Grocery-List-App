package no.ntnu.shoppingList.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import no.ntnu.shoppingList.model.ShoppingList;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class JsonShoppingListPersistence implements ShoppingListPersistence {

    private static final String DATA_DIRECTORY = "shopping-list-data";
    private static final String FILE_EXTENSION = ".json";
    private static final String TEMP_FILE_SUFFIX = ".tmp";

    private final ObjectMapper objectMapper;
    private final Path dataDirectory;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public JsonShoppingListPersistence() {
        this(getDefaultDataDirectory());
    }

    public JsonShoppingListPersistence(String dataDirectoryPath) {
        this.objectMapper = createObjectMapper();
        this.dataDirectory = Paths.get(dataDirectoryPath);
        ensureDataDirectoryExists();
    }

    private static String getDefaultDataDirectory() {
        // Use user home directory for cross-platform compatibility
        // This works in both local development and Eclipse Che environments
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, DATA_DIRECTORY).toString();
    }

    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT); // Pretty print JSON
        return mapper;
    }

    private void ensureDataDirectoryExists() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create data directory: " + dataDirectory, e);
        }
    }

    private Path getFilePath(String title) {
        // Sanitize title for filename
        String sanitizedTitle = sanitizeFilename(title);
        return dataDirectory.resolve(sanitizedTitle + FILE_EXTENSION);
    }

    private String sanitizeFilename(String title) {
        // Replace invalid filename characters with underscores
        return title.replaceAll("[^a-zA-Z0-9\\-_\\s]", "_")
                   .replaceAll("\\s+", "_")
                   .toLowerCase();
    }

    @Override
    public void save(ShoppingList list) throws PersistenceException {
        if (list == null) {
            throw new PersistenceException("Cannot save null shopping list");
        }

        lock.writeLock().lock();
        try {
            Path filePath = getFilePath(list.getTitle());
            Path tempFilePath = Paths.get(filePath.toString() + TEMP_FILE_SUFFIX);

            // Write to temporary file first for atomic operation
            try {
                objectMapper.writeValue(tempFilePath.toFile(), list);

                // Atomic move from temp to final location
                Files.move(tempFilePath, filePath, StandardCopyOption.REPLACE_EXISTING);

            } catch (IOException e) {
                // Clean up temp file if it exists
                try {
                    Files.deleteIfExists(tempFilePath);
                } catch (IOException cleanupException) {
                    // Log cleanup failure but don't mask original exception
                    e.addSuppressed(cleanupException);
                }
                throw new PersistenceException("Failed to save shopping list: " + list.getTitle(), e);
            }

        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public ShoppingList load(String title) throws PersistenceException {
        if (title == null || title.trim().isEmpty()) {
            throw new PersistenceException("Cannot load shopping list with null or empty title");
        }

        lock.readLock().lock();
        try {
            Path filePath = getFilePath(title);

            if (!Files.exists(filePath)) {
                throw new PersistenceException("Shopping list not found: " + title);
            }

            try {
                return objectMapper.readValue(filePath.toFile(), ShoppingList.class);
            } catch (IOException e) {
                throw new PersistenceException("Failed to load shopping list: " + title, e);
            }

        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<ShoppingList> loadAll() throws PersistenceException {
        lock.readLock().lock();
        try {
            List<ShoppingList> lists = new ArrayList<>();

            if (!Files.exists(dataDirectory)) {
                return lists; // Return empty list if directory doesn't exist
            }

            try {
                Files.list(dataDirectory)
                     .filter(path -> path.toString().endsWith(FILE_EXTENSION))
                     .forEach(path -> {
                         try {
                             ShoppingList list = objectMapper.readValue(path.toFile(), ShoppingList.class);
                             lists.add(list);
                         } catch (IOException e) {
                             // Log error but continue with other files
                             System.err.println("Warning: Failed to load shopping list from " + path + ": " + e.getMessage());
                         }
                     });

            } catch (IOException e) {
                throw new PersistenceException("Failed to list shopping lists in directory: " + dataDirectory, e);
            }

            return lists;

        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void delete(String title) throws PersistenceException {
        if (title == null || title.trim().isEmpty()) {
            throw new PersistenceException("Cannot delete shopping list with null or empty title");
        }

        lock.writeLock().lock();
        try {
            Path filePath = getFilePath(title);

            if (!Files.exists(filePath)) {
                throw new PersistenceException("Shopping list not found: " + title);
            }

            try {
                Files.delete(filePath);
            } catch (IOException e) {
                throw new PersistenceException("Failed to delete shopping list: " + title, e);
            }

        } finally {
            lock.writeLock().unlock();
        }
    }

    // Utility methods for testing and maintenance
    public boolean exists(String title) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }

        lock.readLock().lock();
        try {
            return Files.exists(getFilePath(title));
        } finally {
            lock.readLock().unlock();
        }
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public void clearAll() throws PersistenceException {
        lock.writeLock().lock();
        try {
            if (!Files.exists(dataDirectory)) {
                return; // Nothing to clear
            }

            try {
                Files.list(dataDirectory)
                     .filter(path -> path.toString().endsWith(FILE_EXTENSION))
                     .forEach(path -> {
                         try {
                             Files.delete(path);
                         } catch (IOException e) {
                             System.err.println("Warning: Failed to delete " + path + ": " + e.getMessage());
                         }
                     });
            } catch (IOException e) {
                throw new PersistenceException("Failed to clear shopping lists directory: " + dataDirectory, e);
            }

        } finally {
            lock.writeLock().unlock();
        }
    }
}