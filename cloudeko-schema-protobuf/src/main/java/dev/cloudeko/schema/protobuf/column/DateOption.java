package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.attribute.NowDefault;
import dev.cloudeko.schema.protobuf.DateColumn;
import dev.cloudeko.schema.type.DateType;
import dev.cloudeko.schema.type.Type;
import java.util.List;

record DateOption(DateColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new DateType();
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    if (option.hasDefaultValue() && option.getDefaultToday()) {
      throw new DefaultConflictException(kind);
    }
    if (option.hasDefaultValue()) {
      return List.of(kind.literal(option.getDefaultValue()));
    }
    return option.getDefaultToday() ? List.of(new NowDefault()) : List.of();
  }
}
