package dev.cloudeko.schema.mariadb;

import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.command.CommentDdl;
import dev.cloudeko.schema.command.ConstraintDdl;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.command.TableDdl;
import dev.cloudeko.schema.command.TriggerDdl;

record MariaDbDdl(Dialect dialect) implements Ddl {

  @Override
  public TableDdl table() {
    return new MariaDbTableDdl(this);
  }

  @Override
  public MariaDbColumnDdl column() {
    return new MariaDbColumnDdl(this);
  }

  @Override
  public ConstraintDdl constraint() {
    return new MariaDbConstraintDdl(this);
  }

  @Override
  public TriggerDdl trigger() {
    return new MariaDbTriggerDdl(this);
  }

  @Override
  public CommentDdl comment() {
    return new MariaDbCommentDdl(column());
  }
}
