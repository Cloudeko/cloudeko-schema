package dev.cloudeko.schema.protoc;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest;
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorResponse;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SchemaGeneratorTest {

  @TempDir
  Path migrations;

  @Test
  @DisplayName("Reports an unknown dialect as an error")
  void reportUnknownDialect() {
    CodeGeneratorRequest request = CodeGeneratorRequest.newBuilder()
        .setParameter("migrations=" + migrations + ",dialect=oracle").build();

    CodeGeneratorResponse response = new SchemaGenerator().generate(request);

    assertThat(response.getError()).contains("No installed dialect is named 'oracle'");
    assertThat(response.getFileList()).isEmpty();
  }
}
