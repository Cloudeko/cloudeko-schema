module dev.cloudeko.schema.postgres {
  requires transitive dev.cloudeko.schema;

  exports dev.cloudeko.schema.postgres;

  provides dev.cloudeko.schema.Dialect with dev.cloudeko.schema.postgres.PostgresDialect;
}
