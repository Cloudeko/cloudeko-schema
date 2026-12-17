package dev.cloudeko.schema.protobuf.column;

import dev.cloudeko.schema.type.BooleanType;
import dev.cloudeko.schema.type.BytesType;
import dev.cloudeko.schema.type.DateType;
import dev.cloudeko.schema.type.DecimalType;
import dev.cloudeko.schema.type.EnumType;
import dev.cloudeko.schema.type.FloatType;
import dev.cloudeko.schema.type.IntegerType;
import dev.cloudeko.schema.type.JsonType;
import dev.cloudeko.schema.type.TextType;
import dev.cloudeko.schema.type.TimeType;
import dev.cloudeko.schema.type.TimestampType;
import dev.cloudeko.schema.type.Type;
import dev.cloudeko.schema.type.UuidType;

record ValueField(String field, Type natural) implements FieldKind {

  @Override
  public boolean holds(Type type) {
    return switch (type) {
      case TextType _ -> natural instanceof TextType;
      case IntegerType(IntegerType.Size size) -> natural instanceof IntegerType(IntegerType.Size own)
          && size.holds(own);
      case FloatType(FloatType.Size size) -> natural instanceof FloatType(FloatType.Size own) && size.holds(own);
      case UuidType _ -> natural instanceof TextType || natural instanceof BytesType;
      case JsonType _,DecimalType _,DateType _,TimeType _,TimestampType _ -> natural.getClass() == type.getClass()
          || natural instanceof TextType;
      case BooleanType _,BytesType _ -> natural.getClass() == type.getClass();
      case EnumType _ -> false;
    };
  }
}
