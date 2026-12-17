package dev.cloudeko.schema.sqlite;

import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.CommentDdl;
import java.util.List;

record SqliteCommentDdl() implements CommentDdl {

  @Override
  public List<Command> commentColumn(ColumnTransition column) {
    return List.of();
  }

  @Override
  public List<Command> commentTable(TableTransition table) {
    return List.of();
  }
}
