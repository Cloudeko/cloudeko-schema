package dev.cloudeko.schema.attribute;

import dev.cloudeko.schema.Column;
import dev.cloudeko.schema.InvalidSchemaException;
import dev.cloudeko.schema.Table;
import dev.cloudeko.schema.Transition.ColumnTransition;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.change.Change;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

/**
 * The comment of a table or a column.
 *
 * @param text the comment
 */
public record Comment(String text) implements TableAttribute, ColumnAttribute {

  public Comment {
    if (text == null || text.isBlank()) {
      throw new InvalidSchemaException("A comment has no text.");
    }
  }

  @Override
  public Object key() {
    return Comment.class;
  }

  @Override
  public String summary(String table) {
    return table + "_comment";
  }

  @Override
  public void validate(Table table) {
  }

  @Override
  public void validate(Column column) {
  }

  @Override
  public Change.Phase phase() {
    return Change.Phase.COMMENT_TABLES;
  }

  @Override
  public boolean alterable() {
    return true;
  }

  @Override
  public List<Command> add(Ddl ddl, ColumnTransition column) {
    return ddl.comment().commentColumn(column);
  }

  @Override
  public List<Command> drop(Ddl ddl, ColumnTransition column) {
    return ddl.comment().commentColumn(column);
  }

  @Override
  public List<Command> add(Ddl ddl, TableTransition table) {
    return ddl.comment().commentTable(table);
  }

  @Override
  public List<Command> drop(Ddl ddl, TableTransition table) {
    return ddl.comment().commentTable(table);
  }

  @Override
  public List<Command> alter(Ddl ddl, TableTransition table) {
    return ddl.comment().commentTable(table);
  }
}
