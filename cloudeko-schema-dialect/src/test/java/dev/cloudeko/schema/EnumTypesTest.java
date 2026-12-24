package dev.cloudeko.schema;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.cloudeko.schema.attribute.NotNull;
import dev.cloudeko.schema.attribute.PrimaryKey;
import dev.cloudeko.schema.change.AlterColumnType;
import dev.cloudeko.schema.change.AlterEnumType;
import dev.cloudeko.schema.change.Change;
import dev.cloudeko.schema.change.CreateEnumType;
import dev.cloudeko.schema.change.DropEnumType;
import dev.cloudeko.schema.change.MoveEnumType;
import dev.cloudeko.schema.migration.MigrationDirectory;
import dev.cloudeko.schema.migration.MigrationOptions;
import dev.cloudeko.schema.type.EnumType;
import dev.cloudeko.schema.type.IntegerType;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EnumTypesTest {

  private static final Namespace.Name DEFAULT = Namespace.Name.DEFAULT;
  private static final Namespace.Name ALARM = Namespace.Name.of("alarm");
  private static final Namespace.Name CONFIG = Namespace.Name.of("config");

  @TempDir
  Path directory;

  private static EnumType state(Namespace.Name namespace, String... values) {
    return new EnumType(namespace, "state", Stream.of(values).map(value -> new EnumType.Value(value.charAt(0), value))
        .toList(), EnumType.Storage.NAME);
  }

  private static Namespace namespace(Namespace.Name name, String id, EnumType type) {
    return new Namespace(name,
        List.of(Table.of(id, "projects",
            List.of(Column.of("1", "id", new IntegerType(IntegerType.Size.INT64), NotNull.INSTANCE),
                Column.of("2", "state", type)),
            PrimaryKey.of("projects", List.of("id")))));
  }

  private static List<Change> typeChanges(Schema origin, Schema target) {
    return origin.changesTo(target).stream().filter(change -> switch (change) {
      case CreateEnumType _,MoveEnumType _,AlterEnumType _,DropEnumType _ -> true;
      default -> false;
    }).toList();
  }

  @Test
  @DisplayName("Allows enums with one name and other values in two namespaces")
  void allowSameName() {
    Schema schema = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(CONFIG, "OFF")));

    assertThat(schema.enumTypes()).containsExactly(state(ALARM, "ON"), state(CONFIG, "OFF"));
  }

  @Test
  @DisplayName("Refuses enums with one name and other values in one namespace")
  void refuseSameName() {
    assertThatThrownBy(() -> Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(ALARM,
        "OFF")))).isInstanceOf(InvalidSchemaException.class).hasMessageContaining("two enums named state");
  }

  @Test
  @DisplayName("Refuses an enum with the name of a table in its namespace, and allows it in another")
  void refuseTableName() {
    EnumType own = new EnumType(ALARM, "projects", List.of(new EnumType.Value(0, "ON")), EnumType.Storage.NAME);

    assertThatThrownBy(() -> Schema.of(namespace(ALARM, "a", own))).isInstanceOf(InvalidSchemaException.class)
        .hasMessageContaining("a table with the same name");
    assertThat(Schema.of(namespace(ALARM, "a", own.inNamespace(CONFIG))).enumTypes()).hasSize(1);
  }

  @Test
  @DisplayName("Creates an enum in each namespace that uses it")
  void create() {
    Schema target = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(CONFIG, "ON")));

    assertThat(typeChanges(Schema.empty(), target)).containsExactly(new CreateEnumType(state(ALARM, "ON")),
        new CreateEnumType(state(CONFIG, "ON")));
  }

  @Test
  @DisplayName("Moves an enum with its table, and then changes its values")
  void moveAndChange() {
    Schema origin = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")));
    Schema target = Schema.of(namespace(CONFIG, "a", state(CONFIG, "ON", "PAUSED")));

    assertThat(typeChanges(origin, target)).containsExactly(new MoveEnumType(state(ALARM, "ON"), CONFIG),
        new AlterEnumType(state(CONFIG, "ON"), state(CONFIG, "ON", "PAUSED")));
  }

  @Test
  @DisplayName("Moves each of two enums with the table that uses it")
  void swap() {
    Schema origin = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(CONFIG, "OFF")));
    Schema target = Schema.of(namespace(DEFAULT, "b", state(DEFAULT, "OFF")), namespace(Namespace.Name.of("plant"), "a",
        state(Namespace.Name.of("plant"), "ON")));

    assertThat(typeChanges(origin, target)).containsExactly(new MoveEnumType(state(ALARM, "ON"), Namespace.Name.of(
        "plant")), new MoveEnumType(state(CONFIG, "OFF"), DEFAULT));
  }

  @Test
  @DisplayName("Splits an enum of two namespaces: moves it to the first one and creates it in the second")
  void split() {
    Schema origin = Schema.of(namespace(ALARM, "a", state(DEFAULT, "ON")), namespace(CONFIG, "b", state(DEFAULT,
        "ON")));
    Schema target = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(CONFIG, "ON")));

    assertThat(typeChanges(origin, target)).containsExactly(new MoveEnumType(state(DEFAULT, "ON"), ALARM),
        new CreateEnumType(state(CONFIG, "ON")));
  }

  @Test
  @DisplayName("Joins two enums: drops the one that no column uses")
  void join() {
    Schema origin = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(CONFIG, "ON")));
    Schema target = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")), namespace(CONFIG, "b", state(ALARM, "ON")));

    assertThat(typeChanges(origin, target)).containsExactly(new DropEnumType(state(CONFIG, "ON")));
  }

  @Test
  @DisplayName("Does not change a column of numbers whose enum has another namespace")
  void keepNumbers() {
    EnumType numbers = new EnumType(DEFAULT, "state", List.of(new EnumType.Value(0, "ON")), EnumType.Storage.NUMBER);

    assertThat(Schema.of(namespace(ALARM, "a", numbers)).changesTo(Schema.of(namespace(ALARM, "a", numbers.inNamespace(
        ALARM))))).isEmpty();
  }

  @Test
  @DisplayName("Moves the enum of a history that has it in the default namespace, once")
  void moveFromHistory() {
    MigrationDirectory migrations = new MigrationDirectory(directory, List.of(new TestDialect("postgresql")),
        MigrationOptions.defaults().withClock(Clock.fixed(Instant.parse("2026-10-14T07:00:00Z"), ZoneOffset.UTC)));
    Schema target = Schema.of(namespace(ALARM, "a", state(ALARM, "ON")));
    migrations.generate(Schema.of(namespace(ALARM, "a", state(DEFAULT, "ON"))));
    Path before = directory.resolve("20261014070000/migration.json");

    migrations.generate(target);

    assertThat(before).content().contains("\"create_enum_type\"");
    assertThat(directory.resolve("20261014070001/migration.json")).content().contains("\"move_enum_type\"")
        .contains("\"to\" : \"alarm\"");
    assertThat(migrations.generate(target).migration()).isEmpty();
  }

  @Test
  @DisplayName("Leaves the default namespace out of the history, so that an earlier history stays the same")
  void leaveOutDefault() {
    MigrationDirectory migrations = new MigrationDirectory(directory, List.of(new TestDialect("postgresql")),
        MigrationOptions.defaults().withClock(Clock.fixed(Instant.parse("2026-10-14T07:00:00Z"), ZoneOffset.UTC)));

    migrations.generate(Schema.of(namespace(DEFAULT, "a", state(DEFAULT, "ON"))));

    assertThat(directory.resolve("20261014070000/migration.json")).content().contains("\"create_enum_type\"")
        .doesNotContain("\"namespace\"");
  }

  @Test
  @DisplayName("Does not count a new namespace of an enum as a loss of values")
  void keepValues() {
    assertThat(new AlterColumnType(new TableName(ALARM, "projects"), "state", state(DEFAULT, "ON"), state(ALARM, "ON"))
        .warning()).isEmpty();
  }
}
