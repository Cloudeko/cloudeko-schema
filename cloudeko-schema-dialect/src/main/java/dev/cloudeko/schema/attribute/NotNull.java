package dev.cloudeko.schema.attribute;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/** A column that does not accept {@code NULL}. */
public record NotNull() implements ColumnAttribute {

  public static final NotNull INSTANCE = new NotNull();

  @Override
  public void validate(Column column) {
  }

  @Override
  public List<Command> add(Ddl ddl, ColumnTransition column) {
    return ddl.column().setNotNull(column);
  }

  @Override
  public List<Command> drop(Ddl ddl, ColumnTransition column) {
    return ddl.column().dropNotNull(column);
  }
}
