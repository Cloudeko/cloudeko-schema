package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.protobuf.BytesColumn;
import dev.cloudeko.schema.type.BytesType;
import dev.cloudeko.schema.type.Type;
import java.util.HexFormat;
import java.util.List;

record BytesOption(BytesColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return option.getLength() == 0 ? BytesType.unlimited() : BytesType.of(option.getLength());
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    return option.hasDefaultValue() ? List.of(kind.literal(HexFormat.of().formatHex(option.getDefaultValue()
        .toByteArray()))) : List.of();
  }
}
