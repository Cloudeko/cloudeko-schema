package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.protobuf.TimeColumn;
import dev.cloudeko.schema.type.TimeType;
import dev.cloudeko.schema.type.Type;
import java.util.List;

record TimeOption(TimeColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new TimeType();
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    return option.hasDefaultValue() ? List.of(kind.literal(option.getDefaultValue())) : List.of();
  }
}
