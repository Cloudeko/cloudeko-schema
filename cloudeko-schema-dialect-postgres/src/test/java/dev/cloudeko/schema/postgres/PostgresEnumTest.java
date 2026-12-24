package dev.cloudeko.schema.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.Namespace;
import dev.cloudeko.schema.Schema;
import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.attribute.NotNull;
import dev.cloudeko.schema.attribute.PrimaryKey;
import dev.cloudeko.schema.type.EnumType;
import dev.cloudeko.schema.type.IntegerType;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PostgresEnumTest {

  private static final Namespace.Name DEFAULT = Namespace.Name.DEFAULT;
  private static final Namespace.Name ALARM = Namespace.Name.of("alarm");
  private static final Namespace.Name CONFIG = Namespace.Name.of("config");

  private static Namespace projects(Namespace.Name name, String id, Namespace.Name type, String... values) {
    EnumType state = new EnumType(type, "state", Stream.of(values).map(value -> new EnumType.Value(value.charAt(0),
        value)).toList(), EnumType.Storage.NAME);
    return new Namespace(name,
        List.of(
            Table.of(id, "projects", List.of(Column.of("1", "id", new IntegerType(IntegerType.Size.INT64), NotNull.INSTANCE),
                Column.of("2", "state", state)), PrimaryKey.of("projects", List.of("id")))));
  }

  private static List<String> statements(Schema origin, Schema target) {
    return new ScriptWriter(new PostgresDialect(), origin, target).write(origin.changesTo(target)).statements();
  }

  @Test
  @DisplayName("Creates the type in the schema of its table, after the schema")
  void create() {
    assertThat(statements(Schema.empty(), Schema.of(projects(ALARM, "a", ALARM, "ON")))).startsWith(
        "CREATE SCHEMA IF NOT EXISTS \"alarm\"", "CREATE TYPE \"alarm\".\"state\" AS ENUM ('ON')")
        .anySatisfy(sql -> assertThat(sql).startsWith("CREATE TABLE \"alarm\".\"projects\"").contains(
            "\"state\" \"alarm\".\"state\""));
  }

  @Test
  @DisplayName("Names no schema for a type in the default one")
  void createDefault() {
    assertThat(statements(Schema.empty(), Schema.of(projects(DEFAULT, "a", DEFAULT, "ON")))).startsWith(
        "CREATE TYPE \"state\" AS ENUM ('ON')").allSatisfy(sql -> assertThat(sql).doesNotContain("CREATE SCHEMA"));
  }

  @Test
  @DisplayName("Moves the type with its table, without a change of the column")
  void move() {
    assertThat(statements(Schema.of(projects(ALARM, "a", ALARM, "ON")), Schema.of(projects(CONFIG, "a", CONFIG, "ON"))))
        .containsExactly("CREATE SCHEMA IF NOT EXISTS \"config\"",
            "ALTER TABLE \"alarm\".\"projects\" SET SCHEMA \"config\"",
            "CREATE SCHEMA IF NOT EXISTS \"config\"",
            "ALTER TYPE \"alarm\".\"state\" SET SCHEMA \"config\"");
  }

  @Test
  @DisplayName("Moves a type that an earlier version created in the default schema")
  void moveFromDefault() {
    assertThat(statements(Schema.of(projects(ALARM, "a", DEFAULT, "ON")), Schema.of(projects(ALARM, "a", ALARM, "ON"))))
        .containsExactly("CREATE SCHEMA IF NOT EXISTS \"alarm\"", "ALTER TYPE \"state\" SET SCHEMA \"alarm\"");
  }

  @Test
  @DisplayName("Renames and adds values of the type in its schema")
  void alter() {
    assertThat(statements(Schema.of(projects(ALARM, "a", ALARM, "ON")), Schema.of(projects(ALARM, "a", ALARM, "OPEN",
        "PAUSED")))).containsExactly("ALTER TYPE \"alarm\".\"state\" RENAME VALUE 'ON' TO 'OPEN'",
            "ALTER TYPE \"alarm\".\"state\" ADD VALUE 'PAUSED'");
  }

  @Test
  @DisplayName("Replaces the type in its schema when a value goes")
  void replace() {
    assertThat(statements(Schema.of(projects(ALARM, "a", ALARM, "ON", "PAUSED")), Schema.of(projects(ALARM, "a", ALARM,
        "ON")))).containsExactly("ALTER TYPE \"alarm\".\"state\" RENAME TO \"schema_enum_origin\"",
            "CREATE TYPE \"alarm\".\"state\" AS ENUM ('ON')",
            "ALTER TABLE \"alarm\".\"projects\" ALTER COLUMN \"state\" TYPE \"alarm\".\"state\" USING"
                + " \"state\"::text::\"alarm\".\"state\"",
            "DROP TYPE \"alarm\".\"schema_enum_origin\"");
  }

  @Test
  @DisplayName("Converts the column of a table whose type another schema has already")
  void join() {
    assertThat(statements(Schema.of(projects(ALARM, "a", ALARM, "ON"), projects(CONFIG, "b", CONFIG, "ON")), Schema.of(
        projects(ALARM, "a", ALARM, "ON"), projects(CONFIG, "b", ALARM, "ON")))).containsExactly(
            "ALTER TABLE \"config\".\"projects\" ALTER COLUMN \"state\" TYPE \"alarm\".\"state\" USING"
                + " \"state\"::text::\"alarm\".\"state\"",
            "DROP TYPE \"config\".\"state\"");
  }
}
