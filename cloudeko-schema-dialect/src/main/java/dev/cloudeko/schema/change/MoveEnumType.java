package dev.cloudeko.schema.change;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.cloudeko.schema.Namespace;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.type.EnumType;
import java.util.List;

/**
 * Moves an enum type to another namespace, together with the tables whose columns use it.
 *
 * @param origin the enum type in its old namespace
 * @param namespace the new namespace
 */
public record MoveEnumType(@JsonProperty("from") EnumType origin,
    @JsonProperty("to") Namespace.Name namespace) implements TypeChange {

  @Override
  public Phase phase() {
    return Phase.MOVE_TYPES;
  }

  @Override
  public String summary() {
    return "move_enum_" + origin.name() + "_to_" + namespace;
  }

  @Override
  public boolean minor() {
    return true;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return ddl.type().moveType(origin, namespace);
  }
}
