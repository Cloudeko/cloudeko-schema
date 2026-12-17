package dev.cloudeko.schema.change;

import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.UnsupportedChangeException;
import dev.cloudeko.schema.type.Type;

final class LossyTypeChangeException extends UnsupportedChangeException {

  LossyTypeChangeException(TableName table, String column, Type origin, Type target) {
    super("The migration changes the column " + table + "." + column + " from " + origin + " to " + target + ", which"
        + " can lose data and is unsafe. Keep a type that holds every value of " + origin + ", or set allow_unsafe=true"
        + " to apply the change.");
  }
}
