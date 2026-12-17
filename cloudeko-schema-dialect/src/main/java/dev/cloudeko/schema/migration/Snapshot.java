package dev.cloudeko.schema.migration;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.BrokenHistoryException;
import dev.cloudeko.schema.Schema;
import java.nio.file.Path;

record Snapshot(@JsonProperty("schemaVersion") String format, @JsonProperty("storage") Schema storage,
    @JsonProperty("storageHash") SchemaHash hash) {

  private static final String FORMAT = "1";

  Snapshot(Schema storage, SchemaHash hash) {
    this(FORMAT, storage, hash);
  }

  Schema schema(Path file) {
    if (!FORMAT.equals(format)) {
      throw new BrokenHistoryException("The snapshot " + file + " has the format version " + format + ", but this version"
          + " of schema reads version " + FORMAT + ".");
    }
    return storage;
  }
}
