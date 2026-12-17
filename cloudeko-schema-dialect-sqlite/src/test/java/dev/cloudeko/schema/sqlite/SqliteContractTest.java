package dev.cloudeko.schema.sqlite;

import dev.cloudeko.schema.contract.DialectContract;

class SqliteContractTest extends DialectContract {

  SqliteContractTest() {
    super(new SqliteTestDatabase());
  }

}
