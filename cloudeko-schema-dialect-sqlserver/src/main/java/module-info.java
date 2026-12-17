module dev.cloudeko.schema.sqlserver {
  requires transitive dev.cloudeko.schema;

  exports dev.cloudeko.schema.sqlserver;

  provides dev.cloudeko.schema.Dialect with dev.cloudeko.schema.sqlserver.SqlServerDialect;
}
