package dev.cloudeko.schema;

import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.attribute.Collation;
import dev.cloudeko.schema.attribute.Comment;
import dev.cloudeko.schema.attribute.Triggers;
import dev.cloudeko.schema.command.ColumnDdl;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.CommentDdl;
import dev.cloudeko.schema.command.ConstraintDdl;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.command.TableDdl;
import dev.cloudeko.schema.command.TriggerDdl;
import dev.cloudeko.schema.expression.Row;
import dev.cloudeko.schema.expression.SqlEnvironment;
import dev.cloudeko.schema.type.BooleanType;
import dev.cloudeko.schema.type.BytesType;
import dev.cloudeko.schema.type.DateType;
import dev.cloudeko.schema.type.DecimalType;
import dev.cloudeko.schema.type.EnumType;
import dev.cloudeko.schema.type.FloatType;
import dev.cloudeko.schema.type.IntegerType;
import dev.cloudeko.schema.type.JsonType;
import dev.cloudeko.schema.type.Length;
import dev.cloudeko.schema.type.NumberType;
import dev.cloudeko.schema.type.TemporalType;
import dev.cloudeko.schema.type.TextType;
import dev.cloudeko.schema.type.TimeType;
import dev.cloudeko.schema.type.TimestampType;
import dev.cloudeko.schema.type.Type;
import dev.cloudeko.schema.type.UuidType;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

final class TestDialect implements Dialect {

  private final String name;
  private final Ddl ddl = new TestDdl(this);

  TestDialect() {
    this("test");
  }

  TestDialect(String name) {
    this.name = name;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  @Override
  public String string(String text) {
    return "'" + text.replace("'", "''") + "'";
  }

  @Override
  public String type(Table table, Column column) {
    return switch (column.type()) {
      case TextType(Length length) -> length.map(characters -> "TEXT(" + characters + ")", () -> "TEXT");
      case IntegerType(IntegerType.Size size) -> size.name();
      case BooleanType _ -> "BOOLEAN";
      case FloatType _ -> "FLOAT";
      case DecimalType _ -> "DECIMAL";
      case BytesType _ -> "BYTES";
      case UuidType _ -> "UUID";
      case TimestampType _ -> "TIMESTAMP";
      case DateType _ -> "DATE";
      case TimeType _ -> "TIME";
      case JsonType _ -> "JSON";
      case EnumType(_, _, _, EnumType.Storage storage) -> storage.select("TEXT", "INT");
    };
  }

  @Override
  public String literal(Type type, String value) {
    return switch (type) {
      case TextType _ -> string(value);
      case EnumType(_, _, _, EnumType.Storage storage) -> storage.select(string(value), value);
      case BooleanType _,NumberType _,BytesType _,UuidType _,TemporalType _,JsonType _ -> value;
    };
  }

  @Override
  public String currentDate() {
    return "CURRENT_DATE";
  }

  @Override
  public String currentTimestamp() {
    return "CURRENT_TIMESTAMP";
  }

  @Override
  public String randomUuid() {
    return "gen_random_uuid()";
  }

  @Override
  public Ddl ddl() {
    return ddl;
  }

  private record TestDdl(Dialect dialect) implements Ddl {

    @Override
    public TableDdl table() {
      return new TestTableDdl(this);
    }

    @Override
    public ColumnDdl column() {
      return new TestColumnDdl(this);
    }

    @Override
    public ConstraintDdl constraint() {
      return () -> this;
    }

    @Override
    public TriggerDdl trigger() {
      return new TestTriggerDdl(this);
    }

    @Override
    public CommentDdl comment() {
      return new TestCommentDdl(dialect);
    }
  }

  private record TestTriggerDdl(Ddl ddl) implements TriggerDdl {

    @Override
    public List<Command> createTriggers(TableTransition table, Triggers triggers) {
      SqlEnvironment environment = SqlEnvironment.of(ddl.dialect()).with(Row.CURRENT, "NEW").with(Row.NEW, "NEW")
          .with(Row.OLD, "OLD");
      return triggers.runs().stream().<Command> map(mutation -> script -> script.append("CREATE TRIGGER ")
          .name(triggers.name(table.name(), mutation)).append(" AFTER " + mutation.name() + " ON ").table(table.name())
          .append(" SET " + triggers.ordered().stream().map(rewrite -> "NEW." + ddl.dialect().quote(rewrite.column())
              + " = " + rewrite.expression().value(environment)).collect(Collectors.joining(", "))))
          .toList();
    }

    @Override
    public List<Command> dropTriggers(TableTransition table, Triggers triggers) {
      return triggers.runs().stream().<Command> map(mutation -> script -> script.append("DROP TRIGGER ")
          .name(triggers.name(table.name(), mutation))).toList();
    }
  }

  private record TestTableDdl(Ddl ddl) implements TableDdl {

    @Override
    public List<Command> moveTable(TableName table, Namespace.Name namespace) {
      String text = namespace.map(name -> name, () -> "public");
      List<Command> all = new ArrayList<>(createSchema(text));
      all.add(script -> script.append("ALTER TABLE ").table(table).append(" SET SCHEMA ").name(text));
      return all;
    }
  }

  private record TestColumnDdl(Ddl ddl) implements ColumnDdl {

    @Override
    public List<Command> collate(ColumnTransition column, Collation collation) {
      return alterColumnType(column);
    }
  }

  private record TestCommentDdl(Dialect dialect) implements CommentDdl {

    @Override
    public List<Command> commentColumn(ColumnTransition column) {
      String text = column.definition().attribute(Comment.class).map(comment -> dialect.string(comment.text()))
          .orElse("NULL");
      return List.of(script -> script.append("COMMENT ON COLUMN ").table(column.table().name()).append(".")
          .name(column.name()).append(" IS " + text));
    }

    @Override
    public List<Command> commentTable(TableTransition table) {
      String text = table.definition().attribute(Comment.class).map(comment -> dialect.string(comment.text()))
          .orElse("NULL");
      return List.of(script -> script.append("COMMENT ON TABLE ").table(table.name()).append(" IS " + text));
    }
  }
}
