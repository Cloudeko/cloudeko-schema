package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.attribute.RandomUuidDefault;
import dev.cloudeko.schema.protobuf.UuidColumn;
import dev.cloudeko.schema.type.Type;
import dev.cloudeko.schema.type.UuidType;
import java.util.List;

record UuidOption(UuidColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new UuidType();
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    if (option.hasDefaultValue() && option.getDefaultRandom()) {
      throw new DefaultConflictException(kind);
    }
    if (option.hasDefaultValue()) {
      return List.of(kind.literal(option.getDefaultValue()));
    }
    return option.getDefaultRandom() ? List.of(new RandomUuidDefault()) : List.of();
  }
}
