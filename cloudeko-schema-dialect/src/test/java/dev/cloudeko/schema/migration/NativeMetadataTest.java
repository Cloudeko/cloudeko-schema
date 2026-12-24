package dev.cloudeko.schema.migration;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NativeMetadataTest {

  private static final String FILE = "/META-INF/native-image/dev.cloudeko/cloudeko-schema-dialect/reachability-metadata.json";

  private static void collect(Type type, Set<String> names) {
    if (type instanceof ParameterizedType generic) {
      for (Type argument : generic.getActualTypeArguments()) {
        collect(argument, names);
      }
    } else if (type instanceof Class<?> declared && declared.getName().startsWith("dev.cloudeko.schema.")
        && names.add(declared.getName())) {
      if (declared.isRecord()) {
        for (RecordComponent component : declared.getRecordComponents()) {
          collect(component.getGenericType(), names);
        }
      }
      if (declared.isSealed()) {
        for (Class<?> permitted : declared.getPermittedSubclasses()) {
          collect(permitted, names);
        }
      }
      JsonSubTypes subtypes = declared.getAnnotation(JsonSubTypes.class);
      if (subtypes != null) {
        for (JsonSubTypes.Type subtype : subtypes.value()) {
          collect(subtype.value(), names);
        }
      }
    }
  }

  private static Set<String> listed() throws IOException {
    Set<String> names = new TreeSet<>();
    try (InputStream file = NativeMetadataTest.class.getResourceAsStream(FILE)) {
      for (JsonNode entry : new ObjectMapper().readTree(file).get("reflection")) {
        names.add(entry.get("type").asText());
      }
    }
    return names;
  }

  @Test
  @DisplayName("Lists each type of the JSON of a migration and of a snapshot")
  void listTypes() throws IOException {
    Set<String> mapped = new TreeSet<>();
    collect(Migration.class, mapped);
    collect(Snapshot.class, mapped);

    assertThat(listed()).containsExactlyInAnyOrderElementsOf(mapped);
  }
}
