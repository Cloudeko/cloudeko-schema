package dev.cloudeko.schema.change;

import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.attribute.TableAttribute;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Adds an attribute to a table.
 *
 * @param table the table
 * @param attribute the attribute
 */
public record AddTableAttribute(TableName table, TableAttribute attribute) implements TableChange {

  @Override
  public String summary() {
    return "add_" + attribute.summary(table.name());
  }

  @Override
  public boolean minor() {
    return attribute.minor();
  }

  @Override
  public Phase phase() {
    return attribute.phase();
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return attribute.add(ddl, table(transition));
  }
}
