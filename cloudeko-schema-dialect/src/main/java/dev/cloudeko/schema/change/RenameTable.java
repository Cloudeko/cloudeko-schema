package dev.cloudeko.schema.change;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.ArrayList;
import java.util.List;

/**
 * Renames a table and keeps its rows.
 *
 * @param origin the table
 * @param name the new name of the table
 */
public record RenameTable(@JsonProperty("from") TableName origin, @JsonProperty("to") String name) implements TableChange {

  @Override
  public TableName table() {
    return origin.withName(name);
  }

  @Override
  public String summary() {
    return "rename_" + origin.name() + "_to_" + name;
  }

  @Override
  public Phase phase() {
    return Phase.RENAME_TABLES;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    TableTransition table = transition.originTable(origin);
    List<Command> all = new ArrayList<>(ddl.table().renameTable(table, name));
    TableTransition target = new TableTransition(transition, origin.withName(name), table.id());
    for (Column column : table.origin().orElseThrow().columns()) {
      ddl.dialect().typeCheck(origin.name(), column.name(), column.type()).ifPresent(check -> all.addAll(ddl.constraint()
          .renameCheck(target, check, ddl.dialect().typeCheck(name, column.name(), column.type()).orElseThrow())));
    }
    return all;
  }
}
