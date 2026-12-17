package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.ScriptWriter;

record SqlServerVariable(String name) {

  static SqlServerVariable of(ScriptWriter script, String purpose) {
    return new SqlServerVariable("@" + script.internal(purpose + "_" + script.position()));
  }
}
