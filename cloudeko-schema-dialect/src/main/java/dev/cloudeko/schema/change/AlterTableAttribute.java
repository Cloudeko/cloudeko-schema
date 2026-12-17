package dev.cloudeko.schema.change;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.attribute.TableAttribute;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * Changes an attribute of a table that can change in place, such as a primary key or a comment.
 *
 * @param table the table
 * @param origin the attribute before
 * @param target the attribute after, with the same key
 */
public record AlterTableAttribute(TableName table, @JsonProperty("from") TableAttribute origin,
    @JsonProperty("to") TableAttribute target) implements TableChange {

  @Override
  public String summary() {
    return "alter_" + target.summary(table.name());
  }

  @Override
  public boolean minor() {
    return target.minor();
  }

  @Override
  public Phase phase() {
    return target.phase();
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return target.alter(ddl, table(transition));
  }
}
