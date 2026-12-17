package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.attribute.NowDefault;
import dev.cloudeko.schema.protobuf.TimestampColumn;
import dev.cloudeko.schema.type.TimestampType;
import dev.cloudeko.schema.type.Type;
import java.time.Instant;
import java.util.List;

record TimestampOption(TimestampColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new TimestampType();
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    if (option.hasDefaultValue() && option.getDefaultNow()) {
      throw new DefaultConflictException(kind);
    }
    if (option.hasDefaultValue()) {
      return List.of(kind.literal(Instant.ofEpochSecond(option.getDefaultValue().getSeconds(),
          option.getDefaultValue().getNanos()).toString()));
    }
    return option.getDefaultNow() ? List.of(new NowDefault()) : List.of();
  }
}
