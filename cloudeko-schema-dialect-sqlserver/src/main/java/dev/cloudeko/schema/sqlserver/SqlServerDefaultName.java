package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.attribute.ConstraintName;
import java.util.List;

record SqlServerDefaultName(Table table, Column column) {

  String value() {
    return new ConstraintName("df", table.name(), List.of(column.name())).value();
  }
}
