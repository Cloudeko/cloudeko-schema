package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.InvalidSchemaException;
import dev.cloudeko.schema.type.DecimalType;
import dev.cloudeko.schema.type.Type;

record DecimalField(String field) implements FieldKind {

  static final String MESSAGE = "google.type.Decimal";

  @Override
  public Type natural() {
    throw new InvalidSchemaException("The field " + field + " is a " + MESSAGE + ", so it needs a decimal type option with"
        + " a precision.");
  }

  @Override
  public boolean holds(Type type) {
    return type instanceof DecimalType;
  }
}
