package no.ntnu.it1901.group12.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;

/**
 * JSON-based implementation of DataStore using Jackson.
 *
 * <p>Stores application state as JSON in a file on disk. Uses Jackson's ObjectMapper for
 * serialization/deserialization with pretty-printing enabled.
 */
public class JsonDataStore implements DataStore {

  private final File dataFile;
  private final ObjectMapper objectMapper;

  /**
   * Constructs a JsonDataStore with the specified file path.
   *
   * @param filePath the path to the JSON data file
   * @throws IllegalArgumentException if filePath is null or empty
   */
  public JsonDataStore(String filePath) {
    if (filePath == null || filePath.trim().isEmpty()) {
      throw new IllegalArgumentException("File path cannot be null or empty");
    }
    this.dataFile = new File(filePath);
    this.objectMapper = new ObjectMapper();
    this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
  }

  @Override
  public void save(AppState state) throws IOException {
    if (state == null) {
      throw new IllegalArgumentException("State cannot be null");
    }

    // Create parent directory if it doesn't exist
    File parentDir = dataFile.getParentFile();
    if (parentDir != null && !parentDir.exists()) {
      if (!parentDir.mkdirs()) {
        throw new IOException("Failed to create directory: " + parentDir.getAbsolutePath());
      }
    }

    // Write AppState to JSON file with pretty-printing
    objectMapper.writeValue(dataFile, state);
  }

  @Override
  public AppState load() throws IOException {
    // If file doesn't exist, return empty state
    if (!dataFile.exists()) {
      return new AppState();
    }

    // Read and deserialize JSON file to AppState
    try {
      return objectMapper.readValue(dataFile, AppState.class);
    } catch (IOException e) {
      throw new IOException(
          "Failed to load data from " + dataFile.getAbsolutePath() + ": " + e.getMessage(), e);
    }
  }
}
