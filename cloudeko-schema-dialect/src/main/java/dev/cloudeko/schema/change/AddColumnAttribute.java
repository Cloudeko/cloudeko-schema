package dev.cloudeko.schema.change;

import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Adds an attribute to a column.
 *
 * @param table the table
 * @param column the name of the column
 * @param attribute the attribute
 */
public record AddColumnAttribute(TableName table, String column, ColumnAttribute attribute) implements TableChange {

  @Override
  public String summary() {
    return "alter_" + table.name() + "_" + column;
  }

  @Override
  public Phase phase() {
    return Phase.ALTER_COLUMN_ATTRIBUTES;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return attribute.add(ddl, table(transition).column(column));
  }
}
