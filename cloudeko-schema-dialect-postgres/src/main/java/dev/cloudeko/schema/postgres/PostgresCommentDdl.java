package dev.cloudeko.schema.postgres;

import dev.cloudeko.schema.Dialect;
import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.attribute.Comment;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.CommentDdl;
import java.util.List;

record PostgresCommentDdl(Dialect dialect) implements CommentDdl {

  @Override
  public List<Command> commentColumn(ColumnTransition column) {
    return List.of(new CommentOn("COLUMN " + dialect.quote(column.table().name()) + "."
        + dialect.quote(column.name()), column.definition().attribute(Comment.class).map(this::text).orElse("NULL")));
  }

  @Override
  public List<Command> commentTable(TableTransition table) {
    return List.of(new CommentOn("TABLE " + dialect.quote(table.name()),
        table.definition().attribute(Comment.class).map(this::text).orElse("NULL")));
  }

  private String text(Comment comment) {
    return dialect.string(comment.text());
  }

  private record CommentOn(String target, String text) implements Command {

    @Override
    public void render(ScriptWriter script) {
      script.append("COMMENT ON " + target + " IS " + text);
    }
  }
}
