package dev.cloudeko.schema.sqlite;

import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.Transition;
import dev.cloudeko.schema.change.Change;
import dev.cloudeko.schema.command.CommentDdl;
import dev.cloudeko.schema.command.ConstraintDdl;
import dev.cloudeko.schema.command.Ddl;
import dev.cloudeko.schema.command.Plan;
import dev.cloudeko.schema.command.TriggerDdl;
import java.util.List;

record SqliteDdl(Dialect dialect) implements Ddl {

  @Override
  public Plan plan(List<Change> changes, Transition transition) {
    return new SqlitePlan(this, changes, transition);
  }

  @Override
  public SqliteTableDdl table() {
    return new SqliteTableDdl(this);
  }

  @Override
  public SqliteColumnDdl column() {
    return new SqliteColumnDdl(this);
  }

  @Override
  public ConstraintDdl constraint() {
    return new SqliteConstraintDdl(this);
  }

  @Override
  public TriggerDdl trigger() {
    return new SqliteTriggerDdl(this);
  }

  @Override
  public CommentDdl comment() {
    return new SqliteCommentDdl();
  }
}
