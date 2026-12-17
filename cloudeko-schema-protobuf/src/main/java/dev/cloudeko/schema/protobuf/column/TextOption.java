package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.Collation;
import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.protobuf.TextColumn;
import dev.cloudeko.schema.type.TextType;
import dev.cloudeko.schema.type.Type;
import java.util.ArrayList;
import java.util.List;

record TextOption(TextColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return option.getLength() == 0 ? TextType.unlimited() : TextType.of(option.getLength());
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    List<ColumnAttribute> all = new ArrayList<>();
    if (option.hasDefaultValue()) {
      all.add(kind.text(option.getDefaultValue()));
    }
    option.getCollationMap().forEach((dialect, collation) -> all.add(new Collation(dialect, collation)));
    return all;
  }
}
