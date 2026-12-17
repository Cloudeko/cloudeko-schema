package dev.cloudeko.schema.change;

import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;
import java.util.Optional;

/**
 * Drops a table.
 *
 * @param table the table
 */
public record DropTable(TableName table) implements TableChange {

  @Override
  public String summary() {
    return "drop_" + table.name();
  }

  @Override
  public Phase phase() {
    return Phase.DROP_TABLES;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return ddl.table().dropTable(table(transition));
  }

  @Override
  public Optional<String> warning() {
    return Optional.of("drops the table " + table + " and its rows");
  }
}
