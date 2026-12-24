package dev.cloudeko.schema.protobuf;

import dev.cloudeko.aip.cel.Scope;
import dev.cloudeko.aip.cel.Type.Scalar;
import dev.cloudeko.schema.type.BooleanType;
import dev.cloudeko.schema.type.BytesType;
import dev.cloudeko.schema.type.DateType;
import dev.cloudeko.schema.type.DecimalType;
import dev.cloudeko.schema.type.EnumType;
import dev.cloudeko.schema.type.FloatType;
import dev.cloudeko.schema.type.IntegerType;
import dev.cloudeko.schema.type.JsonType;
import dev.cloudeko.schema.type.NumberType;
import dev.cloudeko.schema.type.TemporalType;
import dev.cloudeko.schema.type.TextType;
import dev.cloudeko.schema.type.TimeType;
import dev.cloudeko.schema.type.TimestampType;
import dev.cloudeko.schema.type.Type;
import dev.cloudeko.schema.type.UuidType;
import java.util.Optional;

record CelScalar(Type type) {

  Optional<Scalar> scalar() {
    return switch (type) {
      case BooleanType _ -> Optional.of(Scalar.BOOL);
      case IntegerType _ -> Optional.of(Scalar.INT);
      case FloatType _,DecimalType _ -> Optional.of(Scalar.DOUBLE);
      case TextType _,UuidType _ -> Optional.of(Scalar.STRING);
      case BytesType _ -> Optional.of(Scalar.BYTES);
      case TimestampType _ -> Optional.of(Scalar.TIMESTAMP);
      case DateType _,TimeType _,JsonType _ -> Optional.empty();
      case EnumType(_, _, _, EnumType.Storage storage) -> Optional.of(storage.select(Scalar.STRING, Scalar.INT));
    };
  }

  void declare(Scope.Builder builder, String field, String column, boolean nullable) {
    switch (type) {
      case UuidType _ -> builder.uuid(field, column, nullable);
      case BooleanType _,NumberType _,TextType _,BytesType _,TemporalType _,JsonType _,EnumType _ -> scalar()
          .ifPresent(
              scalar -> {
                if (nullable) {
                  builder.nullable(field, scalar, column);
                } else {
                  builder.column(field, scalar, column);
                }
              });
    }
  }
}
