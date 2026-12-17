package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.attribute.Collation;
import dev.cloudeko.schema.command.Clause;

record SqlServerColumnType(Table table, Column column) implements Clause {

  @Override
  public void write(ScriptWriter script) {
    Dialect dialect = script.dialect();
    script.name(column.name()).append(" " + dialect.type(table, column));
    column.attributes(Collation.class).stream().filter(collation -> collation.appliesTo(dialect))
        .forEach(collation -> script.append(" COLLATE " + collation.bareName()));
  }
}
