package dev.cloudeko.schema.mariadb;

import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.attribute.Comment;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.CommentDdl;
import java.util.List;

record MariaDbCommentDdl(MariaDbColumnDdl columns) implements CommentDdl {

  @Override
  public List<Command> commentColumn(ColumnTransition column) {
    return column.origin().isPresent() ? columns.modify(column) : List.of();
  }

  @Override
  public List<Command> commentTable(TableTransition table) {
    String text = table.definition().attribute(Comment.class).map(Comment::text).orElse("");
    return List.of(new TableComment(table.name(), columns.ddl().dialect().string(text)));
  }

  private record TableComment(TableName table, String text) implements Command {

    @Override
    public void render(ScriptWriter script) {
      script.append("ALTER TABLE ").table(table).append(" COMMENT = " + text);
    }
  }
}
