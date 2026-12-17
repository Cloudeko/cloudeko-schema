package dev.cloudeko.schema.change;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.type.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Renames a column and keeps its values.
 *
 * @param table the table
 * @param origin the name of the column
 * @param target the new name of the column
 */
public record RenameColumn(TableName table, @JsonProperty("from") String origin, @JsonProperty("to") String target)
    implements
      TableChange {

  @Override
  public String summary() {
    return "rename_" + table.name() + "_" + origin + "_to_" + target;
  }

  @Override
  public Phase phase() {
    return Phase.RENAME_COLUMNS;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    TableTransition table = table(transition);
    ColumnTransition column = table.column(target);
    List<Command> all = new ArrayList<>(ddl.column().renameColumn(column, origin));
    Type type = column.origin().orElseThrow().type();
    String name = table.name().name();
    ddl.dialect().typeCheck(name, origin, type).ifPresent(check -> all.addAll(ddl.constraint().renameCheck(table, check,
        ddl.dialect().typeCheck(name, target, type).orElseThrow())));
    return all;
  }
}
