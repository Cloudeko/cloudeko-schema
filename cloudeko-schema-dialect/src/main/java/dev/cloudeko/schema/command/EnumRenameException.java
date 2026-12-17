package dev.cloudeko.schema.command;

import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.UnsupportedChangeException;
import dev.cloudeko.schema.type.EnumType;

final class EnumRenameException extends UnsupportedChangeException {

  EnumRenameException(Dialect dialect, EnumType type, EnumType.Rename rename) {
    super("The enum " + type.name() + " renames the value " + rename.origin() + " to " + rename.target() + ", but the"
        + " columns of the " + dialect.name() + " dialect store the value names. Keep the name " + rename.origin()
        + ", or store the value numbers with the integer type option.");
  }
}
