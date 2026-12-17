package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.protobuf.DecimalColumn;
import dev.cloudeko.schema.type.DecimalType;
import dev.cloudeko.schema.type.Type;
import java.util.List;

record DecimalOption(DecimalColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new DecimalType(option.getPrecision(), option.getScale());
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    return option.hasDefaultValue() ? List.of(kind.literal(option.getDefaultValue())) : List.of();
  }
}
