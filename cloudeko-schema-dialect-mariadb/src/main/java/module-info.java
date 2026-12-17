module dev.cloudeko.schema.mariadb {
  requires transitive dev.cloudeko.schema;

  exports dev.cloudeko.schema.mariadb;

  provides dev.cloudeko.schema.Dialect with dev.cloudeko.schema.mariadb.MariaDbDialect;
}
