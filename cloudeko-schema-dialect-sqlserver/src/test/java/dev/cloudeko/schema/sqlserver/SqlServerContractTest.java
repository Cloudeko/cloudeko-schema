package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.contract.DialectContract;

class SqlServerContractTest extends DialectContract {

  SqlServerContractTest() {
    super(new SqlServerTestDatabase());
  }

}
