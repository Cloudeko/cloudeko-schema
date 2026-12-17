package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.type.Type;
import java.util.List;

record NaturalOption() implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return kind.natural();
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    return List.of();
  }
}
