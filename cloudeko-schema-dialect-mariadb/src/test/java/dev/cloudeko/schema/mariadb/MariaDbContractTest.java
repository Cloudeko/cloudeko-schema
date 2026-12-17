package dev.cloudeko.schema.mariadb;

import dev.cloudeko.schema.contract.DialectContract;

class MariaDbContractTest extends DialectContract {

  MariaDbContractTest() {
    super(new MariaDbTestDatabase());
  }

}
