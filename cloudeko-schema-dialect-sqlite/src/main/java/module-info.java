module dev.cloudeko.schema.sqlite {
  requires transitive dev.cloudeko.schema;

  exports dev.cloudeko.schema.sqlite;

  provides dev.cloudeko.schema.Dialect with dev.cloudeko.schema.sqlite.SqliteDialect;
}
