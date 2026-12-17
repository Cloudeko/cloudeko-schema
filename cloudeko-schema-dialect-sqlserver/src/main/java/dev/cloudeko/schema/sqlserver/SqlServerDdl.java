package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.command.ColumnDdl;
import dev.cloudeko.schema.command.CommentDdl;
import dev.cloudeko.schema.command.ConstraintDdl;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.command.TableDdl;
import dev.cloudeko.schema.command.TriggerDdl;

record SqlServerDdl(Dialect dialect) implements Ddl {

  @Override
  public TableDdl table() {
    return new SqlServerTableDdl(this);
  }

  @Override
  public ColumnDdl column() {
    return new SqlServerColumnDdl(this);
  }

  @Override
  public ConstraintDdl constraint() {
    return new SqlServerConstraintDdl(this);
  }

  @Override
  public TriggerDdl trigger() {
    return new SqlServerTriggerDdl(this);
  }

  @Override
  public CommentDdl comment() {
    return new SqlServerCommentDdl(dialect);
  }
}
