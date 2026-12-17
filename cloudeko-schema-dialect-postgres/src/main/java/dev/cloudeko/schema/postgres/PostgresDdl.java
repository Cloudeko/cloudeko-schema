package dev.cloudeko.schema.postgres;

import dev.cloudeko.schema.command.ColumnDdl;
import dev.cloudeko.schema.command.CommentDdl;
import dev.cloudeko.schema.command.ConstraintDdl;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.command.TableDdl;
import dev.cloudeko.schema.command.TriggerDdl;
import dev.cloudeko.schema.command.TypeDdl;

record PostgresDdl(PostgresDialect dialect) implements Ddl {

  @Override
  public TableDdl table() {
    return new PostgresTableDdl(this);
  }

  @Override
  public ColumnDdl column() {
    return new PostgresColumnDdl(this);
  }

  @Override
  public ConstraintDdl constraint() {
    return () -> this;
  }

  @Override
  public TypeDdl type() {
    return new PostgresTypeDdl(this);
  }

  @Override
  public TriggerDdl trigger() {
    return new PostgresTriggerDdl(this);
  }

  @Override
  public CommentDdl comment() {
    return new PostgresCommentDdl(dialect);
  }
}
