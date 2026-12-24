package dev.cloudeko.schema.postgres;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.attribute.Check;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.type.BooleanType;
import dev.cloudeko.schema.type.BytesType;
import dev.cloudeko.schema.type.DateType;
import dev.cloudeko.schema.type.DecimalLimit;
import dev.cloudeko.schema.type.DecimalType;
import dev.cloudeko.schema.type.EnumType;
import dev.cloudeko.schema.type.FloatType;
import dev.cloudeko.schema.type.IntegerType;
import dev.cloudeko.schema.type.JsonType;
import dev.cloudeko.schema.type.Length;
import dev.cloudeko.schema.type.TextType;
import dev.cloudeko.schema.type.TimeType;
import dev.cloudeko.schema.type.TimestampType;
import dev.cloudeko.schema.type.Type;
import dev.cloudeko.schema.type.UuidType;
import java.util.Optional;

/**
 * The DDL of PostgreSQL 13 and later.
 */
public final class PostgresDialect implements Dialect {

  public static final String NAME = "postgresql";

  private static final DecimalLimit DECIMAL = new DecimalLimit("PostgreSQL", 1000, 1000);

  private final Ddl ddl = new PostgresDdl(this);

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  @Override
  public String string(String text) {
    return "'" + text.replace("'", "''") + "'";
  }

  @Override
  public String type(Table table, Column column) {
    return switch (column.type()) {
      case BooleanType _ -> "boolean";
      case IntegerType(IntegerType.Size size) -> size.select("integer", "bigint");
      case FloatType(FloatType.Size size) -> size.select("real", "double precision");
      case DecimalType type -> DECIMAL.sql("numeric", table, column, type);
      case TextType(Length length) -> length.map(characters -> "varchar(" + characters + ")", () -> "text");
      case BytesType _ -> "bytea";
      case UuidType _ -> "uuid";
      case TimestampType _ -> "timestamptz";
      case DateType _ -> "date";
      case TimeType _ -> "time";
      case JsonType _ -> "jsonb";
      case EnumType type -> type.storage().select(typeName(type), "integer");
    };
  }

  /**
   * Gives the name of an enum type in a statement, with its schema unless it is in the default one.
   *
   * @param type the enum type
   * @return the quoted name, such as {@code "billing"."payment_method"}
   */
  String typeName(EnumType type) {
    return quote(new TableName(type.namespace(), type.name()));
  }

  @Override
  public String literal(Type type, String value) {
    return switch (type) {
      case BooleanType _ -> value;
      case IntegerType _ -> value;
      case FloatType _ -> value;
      case DecimalType _ -> value;
      case BytesType _ -> string("\\x" + value);
      case TextType _ -> string(value);
      case UuidType _ -> string(value);
      case TimestampType _ -> string(value);
      case DateType _ -> string(value);
      case TimeType _ -> string(value);
      case JsonType _ -> string(value);
      case EnumType(_, _, _, EnumType.Storage storage) -> storage.select(string(value), value);
    };
  }

  @Override
  public String currentDate() {
    return "((CURRENT_TIMESTAMP AT TIME ZONE 'UTC')::date)";
  }

  @Override
  public String currentTimestamp() {
    return "CURRENT_TIMESTAMP";
  }

  @Override
  public String randomUuid() {
    return "gen_random_uuid()";
  }

  @Override
  public Ddl ddl() {
    return ddl;
  }

  /**
   * Returns a body in dollar quotes, such as the body of a plpgsql function: {@code $schema$ ... $schema$}. The
   * tag is the first of {@code Cloudeko Schema}, {@code schema1}, {@code schema2} and so on that the body does not
   * contain, so the body needs no escaping. Flyway keeps the semicolons inside dollar quotes in one statement.
   *
   * @param body the body, for example {@code BEGIN NEW.total := 0; RETURN NEW; END;}
   * @return the quoted body
   */
  public String dollarQuote(String body) {
    String tag = "$schema$";
    for (int i = 1; body.contains(tag); i++) {
      tag = "$schema" + i + "$";
    }
    return tag + "\n" + body + "\n" + tag;
  }

  @Override
  public Optional<Check> typeCheck(String table, String column, Type type) {
    return type instanceof EnumType(_, _, _, EnumType.Storage storage)
        ? storage.select(Optional.empty(), Dialect.super.typeCheck(table, column, type))
        : Optional.empty();
  }
}
