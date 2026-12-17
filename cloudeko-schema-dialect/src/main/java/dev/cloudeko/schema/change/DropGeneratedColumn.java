package dev.cloudeko.schema.change;

import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.ArrayList;
import java.util.List;

/**
 * Drops a generated column, before the changes of the columns that it reads. The values come from its expression, so
 * the drop loses none: a migration that changes the column adds it again.
 *
 * @param table the table
 * @param column the name of the column before the migration
 */
public record DropGeneratedColumn(TableName table, String column) implements TableChange {

  @Override
  public String summary() {
    return "drop_generated_" + table.name() + "_" + column;
  }

  @Override
  public Phase phase() {
    return Phase.DROP_GENERATED_COLUMNS;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    TableTransition target = table(transition);
    ColumnTransition origin = target.originColumn(column);
    List<Command> all = new ArrayList<>();
    ddl.dialect().typeCheck(target.name().name(), column, origin.origin().orElseThrow().type())
        .ifPresent(check -> all.addAll(ddl.constraint().dropCheck(target, check)));
    all.addAll(ddl.column().dropColumn(origin));
    return all;
  }
}
