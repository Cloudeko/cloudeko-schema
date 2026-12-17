package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.contract.ContainerDatabase;
import org.flywaydb.core.api.configuration.ClassicConfiguration;
import org.flywaydb.core.internal.parser.Parser;
import org.flywaydb.core.internal.parser.ParsingContext;
import org.flywaydb.database.sqlserver.SQLServerParser;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

final class SqlServerTestDatabase extends ContainerDatabase {

  private static final MSSQLServerContainer CONTAINER = new MSSQLServerContainer(
      System.getProperty("cloudeko.schema.test.sqlserver.image", "mcr.microsoft.com/mssql/server:2022-latest"))
      .acceptLicense();

  SqlServerTestDatabase() {
    super(CONTAINER);
  }

  @Override
  public Dialect dialect() {
    return new SqlServerDialect();
  }

  @Override
  public Parser flywayParser() {
    return new SQLServerParser(new ClassicConfiguration(), new ParsingContext());
  }

  @Override
  public Command trigger(TableName items, TableName log) {
    return sql -> {
      String insert = "  INSERT INTO " + sql.dialect().quote(log) + " ([item], [note]) SELECT [id], ";
      sql.isolate().append("CREATE TRIGGER [tg_items_log] ON ").table(items).append(" AFTER INSERT AS\nBEGIN\n"
          + "  SET NOCOUNT ON;\n" + insert + "N'first' FROM inserted;\n" + insert + "N'second' FROM inserted;\n"
          + "END");
    };
  }

  @Override
  protected String url(String server, String database) {
    return server + ";databaseName=" + database;
  }
}
