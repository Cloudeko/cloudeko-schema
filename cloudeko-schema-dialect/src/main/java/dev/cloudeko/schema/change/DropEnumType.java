package dev.cloudeko.schema.change;

import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.type.EnumType;
import java.util.List;

/**
 * Drops an enum type that no column of the target schema uses.
 *
 * @param type the enum type
 */
public record DropEnumType(EnumType type) implements TypeChange {

  @Override
  public Phase phase() {
    return Phase.DROP_TYPES;
  }

  @Override
  public String summary() {
    return "drop_enum_" + type.name();
  }

  @Override
  public boolean minor() {
    return true;
  }

  @Override
  public List<Command> commands(Ddl ddl, Transition transition) {
    return ddl.type().dropType(type);
  }
}
