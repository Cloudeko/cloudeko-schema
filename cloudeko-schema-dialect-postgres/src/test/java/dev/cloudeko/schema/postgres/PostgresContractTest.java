package dev.cloudeko.schema.postgres;

import dev.cloudeko.schema.contract.DialectContract;

class PostgresContractTest extends DialectContract {

  PostgresContractTest() {
    super(new PostgresTestDatabase());
  }

}
