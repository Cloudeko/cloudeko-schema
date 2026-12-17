package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.attribute.ColumnAttribute;
import dev.cloudeko.schema.attribute.Identity;
import dev.cloudeko.schema.protobuf.IntegerColumn;
import dev.cloudeko.schema.type.IntegerType;
import dev.cloudeko.schema.type.Type;
import java.util.ArrayList;
import java.util.List;

record IntegerOption(IntegerColumn option) implements ColumnTypeOption {

  @Override
  public Type type(FieldKind kind) {
    return new IntegerType(size(kind));
  }

  private IntegerType.Size size(FieldKind kind) {
    return switch (option.getFormat()) {
      case FORMAT_INT32 -> IntegerType.Size.INT32;
      case FORMAT_INT64 -> IntegerType.Size.INT64;
      case FORMAT_UNSPECIFIED, UNRECOGNIZED -> kind.natural() instanceof IntegerType(IntegerType.Size size) ? size
          : IntegerType.Size.INT32;
    };
  }

  @Override
  public List<ColumnAttribute> attributes(FieldKind kind) {
    List<ColumnAttribute> all = new ArrayList<>();
    if (option.hasDefaultValue()) {
      all.add(kind.literal(String.valueOf(option.getDefaultValue())));
    }
    if (option.getIdentity()) {
      all.add(Identity.INSTANCE);
    }
    return all;
  }
}
