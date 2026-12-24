package dev.cloudeko.schema.postgres;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.attribute.Collation;
import dev.cloudeko.schema.attribute.Default;
import dev.cloudeko.schema.command.ColumnDdl;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Command.AlterColumn;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.type.EnumType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

record PostgresColumnDdl(Ddl ddl) implements ColumnDdl {

  @Override
  public List<Command> alterColumnType(ColumnTransition column) {
    if (keepsType(column)) {
      return List.of();
    }
    Optional<Default> value = column.definition().attribute(Default.class);
    List<Command> all = new ArrayList<>();
    value.ifPresent(_ -> all.addAll(dropDefault(column)));
    String type = type(column);
    String text = column.origin().orElseThrow().type() instanceof EnumType(_, _, _, EnumType.Storage storage)
        ? storage.select("::text", "")
        : "";
    all.add(new AlterColumn(column.table().name(), column.name(), "TYPE " + type + collation(column) + " USING "
        + ddl.dialect().quote(column.name()) + text + "::" + type));
    value.ifPresent(_ -> all.addAll(setDefault(column)));
    return all;
  }

  @Override
  public List<Command> addIdentity(ColumnTransition column) {
    List<Command> all = new ArrayList<>(ColumnDdl.super.addIdentity(column));
    all.add(new IdentityRestart(column.table().name(), column.name()));
    return all;
  }

  @Override
  public List<Command> collate(ColumnTransition column, Collation collation) {
    if (!collation.appliesTo(ddl.dialect())) {
      return List.of();
    }
    return List.of(new AlterColumn(column.table().name(), column.name(), "TYPE " + type(column)
        + collation(column)));
  }

  /** Tells if the column has the target type already, also when it is an enum type that the migration changes itself. */
  private boolean keepsType(ColumnTransition column) {
    Column origin = column.origin().orElseThrow();
    if (origin.type() instanceof EnumType type && type.storage().select(true, false)) {
      return column.table().transition().targetType(type).filter(column.definition().type()::equals).isPresent();
    }
    return ddl.dialect().type(column.table().origin().orElseThrow(), origin).equals(type(column));
  }

  private String type(ColumnTransition column) {
    return ddl.dialect().type(column.table().definition(), column.definition());
  }

  private String collation(ColumnTransition column) {
    Dialect dialect = ddl.dialect();
    return column.definition().collation(dialect.name()).map(name -> " COLLATE " + dialect.quote(name)).orElse("");
  }

  private record IdentityRestart(TableName table, String column) implements Command {

    @Override
    public void render(ScriptWriter script) {
      Dialect dialect = script.dialect();
      script.append("SELECT setval(pg_get_serial_sequence(" + dialect.string(dialect.quote(table)) + ", "
          + dialect.string(column) + "), COALESCE(MAX(").name(column).append("), 0) + 1, false) FROM ").table(table);
    }
  }
}
