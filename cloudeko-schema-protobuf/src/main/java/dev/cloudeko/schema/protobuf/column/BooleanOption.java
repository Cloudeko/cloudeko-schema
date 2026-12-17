package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.protobuf.BooleanColumn;
import dev.cloudeko.schema.type.BooleanType;
import dev.cloudeko.schema.type.Type;
import java.util.List;

record BooleanOption(BooleanColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new BooleanType();
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    return option.hasDefaultValue() ? List.of(kind.literal(String.valueOf(option.getDefaultValue()))) : List.of();
  }
}
