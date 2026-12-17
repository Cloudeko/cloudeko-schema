package dev.cloudeko.schema.change;

import dev.cloudeko.schema.Namespace;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Creates a table, without its foreign keys.
 *
 * @param namespace the namespace of the table
 * @param definition the table without its foreign keys
 */
public record CreateTable(Namespace.Name namespace, Table definition) implements TableChange {

  @Override
  public TableName table() {
    return new TableName(namespace, definition.name());
  }

  @Override
  public String summary() {
    return "create_" + definition.name();
  }

  @Override
  public Phase phase() {
    return Phase.CREATE_TABLES;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return ddl.table().createTable(table(transition), definition);
  }
}
