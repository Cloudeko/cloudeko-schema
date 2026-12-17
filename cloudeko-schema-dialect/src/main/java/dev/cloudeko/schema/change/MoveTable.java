package dev.cloudeko.schema.change;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.Namespace;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Moves a table to another namespace and keeps its rows.
 *
 * @param origin the table, with its new name in its old namespace
 * @param namespace the new namespace
 */
public record MoveTable(@JsonProperty("from") TableName origin,
    @JsonProperty("to") Namespace.Name namespace) implements TableChange {

  @Override
  public TableName table() {
    return origin.inNamespace(namespace);
  }

  @Override
  public String summary() {
    return "move_" + origin.name() + "_to_" + namespace;
  }

  @Override
  public Phase phase() {
    return Phase.MOVE_TABLES;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return ddl.table().moveTable(origin, namespace);
  }
}
