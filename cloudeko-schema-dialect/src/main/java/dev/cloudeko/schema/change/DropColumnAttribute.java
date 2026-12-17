package dev.cloudeko.schema.change;

import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Drops an attribute of a column.
 *
 * @param table the table
 * @param column the name of the column
 * @param attribute the attribute
 */
public record DropColumnAttribute(TableName table, String column, ColumnAttribute attribute) implements TableChange {

  @Override
  public String summary() {
    return "alter_" + table.name() + "_" + column;
  }

  @Override
  public Phase phase() {
    return Phase.DROP_COLUMN_ATTRIBUTES;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return attribute.drop(ddl, table(transition).column(column));
  }
}
