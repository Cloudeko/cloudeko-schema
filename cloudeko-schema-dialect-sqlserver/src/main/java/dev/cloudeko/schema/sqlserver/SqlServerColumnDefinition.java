package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.attribute.Default;
import dev.cloudeko.schema.attribute.Generated;
import dev.cloudeko.schema.attribute.Identity;
import dev.cloudeko.schema.command.Clause;
import dev.cloudeko.schema.expression.SqlEnvironment;
import java.util.Optional;

record SqlServerColumnDefinition(Table table, Column column) implements Clause {

  @Override
  public void write(ScriptWriter script) {
    Optional<Generated> generation = column.attribute(Generated.class);
    if (generation.isPresent()) {
      script.name(column.name()).append(" AS CAST((" + generation.get().expression().value(SqlEnvironment.of(script
          .dialect())) + ") AS " + script.dialect().type(table, column) + ") PERSISTED");
      return;
    }
    script.clause(new SqlServerColumnType(table, column));
    if (column.attribute(Identity.class).isPresent()) {
      script.append(" IDENTITY(1, 1)");
    }
    script.append(column.nullable() ? " NULL" : " NOT NULL");
    column.attribute(Default.class).ifPresent(value -> script.append(" CONSTRAINT ")
        .name(new SqlServerDefaultName(table, column).value())
        .append(" DEFAULT " + script.dialect().defaultValue(column, value)));
  }
}
