# Cloudeko Schema

Cloudeko Schema generates SQL migration files from protobuf messages. You mark messages as tables with protobuf options.
When protoc runs, the Cloudeko Schema plugin compares the messages with the schema of the latest migration and writes a new
migration for each database that you choose. You apply the migrations with Flyway or another migration tool.
Cloudeko Schema supports PostgreSQL, MariaDB, SQL Server and SQLite.

## Requirements

- Java 25 or later.
- protoc 4.x, for example through [protobuf-maven-plugin](https://ascopes.github.io/protobuf-maven-plugin/).
- One of these databases:

  | Database   | Minimum version |
  | ---------- | --------------- |
  | PostgreSQL | 13              |
  | MariaDB    | 11.4            |
  | SQL Server | 2017            |
  | SQLite     | 3.35            |

## Get started

Follow [Get started](docs/get-started.md) to generate a first PostgreSQL migration from one table message.
The [documentation](docs/README.md) covers every option, dialect and error.

## Modules

| Module                       | Package                           | Contents                                                                  |
| ---------------------------- | --------------------------------- | ------------------------------------------------------------------------- |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema`            | The schema model, `Dialect`, `ScriptWriter` and the exceptions            |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema.attribute`  | The column and table attributes, such as `Index` and `ForeignKey`         |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema.change`     | The changes between two schemas, such as `AddColumn`                      |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema.command`    | The `Ddl` of a dialect, its commands and clauses                          |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema.expression` | The SQL expressions of checks and triggers, such as `Comparison`          |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema.migration`  | `MigrationDirectory`, `MigrationPlan` and `MigrationOptions`              |
| `cloudeko-schema-dialect`           | `dev.cloudeko.schema.type`       | The column types, such as `TextType` and `IntegerType`                    |
| `cloudeko-schema-dialect-postgres`  | `dev.cloudeko.schema.postgres`   | `PostgresDialect`                                                         |
| `cloudeko-schema-dialect-mariadb`   | `dev.cloudeko.schema.mariadb`    | `MariaDbDialect`                                                          |
| `cloudeko-schema-dialect-sqlserver` | `dev.cloudeko.schema.sqlserver`  | `SqlServerDialect`                                                        |
| `cloudeko-schema-dialect-sqlite`    | `dev.cloudeko.schema.sqlite`     | `SqliteDialect`                                                           |
| `cloudeko-schema-protobuf`          | `dev.cloudeko.schema.protobuf`   | `cloudeko/schema/v1/options.proto` and `ProtoSchema`                             |
| `cloudeko-schema-protoc`            | `dev.cloudeko.schema.protoc`     | `protoc-gen-cloudeko-schema`, as a shaded JAR                                    |
| `cloudeko-schema-it`                | `dev.cloudeko.schema.it`         | Tests that run the plugin in a build and apply the migrations with Flyway |

## Documentation

- [Cloudeko Schema](docs/README.md): the overview and the map of the documentation.
- [Get started](docs/get-started.md)
- [Migrations](docs/migrations/README.md): generate, apply and merge migrations.
- [Schemas](docs/schemas/README.md): the protobuf options and the column types.
- [Dialects](docs/dialects/README.md): what each database supports, and how to write a dialect.

## Run the tests

Each dialect module runs the contract tests of `cloudeko-schema-dialect` against its database, which check that Flyway runs
the statements of the dialect. `cloudeko-schema-it` runs
`protoc-gen-cloudeko-schema` through protobuf-maven-plugin on a schema that changes in three steps, and applies the
migrations to every database. It also runs the behavior cases of
[`cloudeko-schema-it/src/test/cases`](cloudeko-schema-it/src/test/cases/README.md): SQL files that state what the generated schema
does on each database, such as its columns and keys, the rows after a migration, or the error of an assert. Testcontainers starts PostgreSQL, MariaDB and SQL Server in Docker, and SQLite runs in process.
Start Docker, then run:

```sh
mvn verify
```

To test another server version, set its image with a system property:

| Property                        | Default                                      |
| ------------------------------- | -------------------------------------------- |
| `cloudeko.schema.test.postgres.image`  | `postgres:17-alpine`                         |
| `cloudeko.schema.test.mariadb.image`   | `mariadb:13.0`                               |
| `cloudeko.schema.test.sqlserver.image` | `mcr.microsoft.com/mssql/server:2022-latest` |

For example: `mvn verify -Dcloudeko.schema.test.mariadb.image=mariadb:11.4`.

To test the oldest version of each server that Cloudeko Schema supports, run:

```sh
mvn verify -Poldest-databases
```

## Resources

Cloudeko Schema uses ideas and formats from these projects and documents:

- [Prisma Migrate](https://www.prisma.io/docs/orm/prisma-migrate): the folder for each migration, named with its time
  and a description, and turning off foreign keys while SQLite rebuilds a table.
- [SQLite ALTER TABLE](https://www.sqlite.org/lang_altertable.html#otheralter): the steps that rebuild a table for
  changes that SQLite cannot make in place.
- [Flyway](https://documentation.red-gate.com/fd): the SQL file names, wildcard locations and script configuration
  files.
- [protoc plugin protocol](https://github.com/protocolbuffers/protobuf/blob/main/src/google/protobuf/compiler/plugin.proto):
  the request and response that protoc exchanges with `protoc-gen-cloudeko-schema`.
- [Vert.x gRPC protoc plugin](https://github.com/eclipse-vertx/vertx-grpc/tree/main/vertx-grpc-protoc-plugin2): the
  structure of `protoc-gen-cloudeko-schema` and its shaded JAR.
- [protobuf-maven-plugin](https://ascopes.github.io/protobuf-maven-plugin/): runs protoc and the plugin in Maven
  builds.

## License

Apache License 2.0. See [LICENSE](LICENSE).
