package dev.cloudeko.schema.change;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Changes an attribute of a column.
 *
 * @param table the table
 * @param column the name of the column
 * @param origin the attribute before
 * @param target the attribute after, with the same key
 */
public record AlterColumnAttribute(TableName table, String column, @JsonProperty("from") ColumnAttribute origin,
    @JsonProperty("to") ColumnAttribute target) implements TableChange {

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
    return target.alter(ddl, table(transition).column(column));
  }
}
