package dev.cloudeko.schema.sqlserver;

import dev.cloudeko.schema.ScriptWriter;
import dev.cloudeko.schema.TableName;
import dev.cloudeko.schema.Transition.TableTransition;
import dev.cloudeko.schema.attribute.Check;
import dev.cloudeko.schema.attribute.ForeignKey;
import dev.cloudeko.schema.attribute.Index;
import dev.cloudeko.schema.command.Clause;
import dev.cloudeko.schema.command.Command;
import dev.cloudeko.schema.command.ConstraintDdl;
import dev.cloudeko.schema.command.Ddl;
import java.util.List;

record SqlServerConstraintDdl(Ddl ddl) implements ConstraintDdl {

  @Override
  public List<Command> dropIndex(TableTransition table, Index index) {
    return List.of(new DropIndex(table.name(), index.name()));
  }

  @Override
  public Clause foreignKey(ForeignKey key) {
    return new ForeignKeyConstraint(key);
  }

  private record DropIndex(TableName table, String name) implements Command {

    @Override
    public void render(ScriptWriter script) {
      script.append("DROP INDEX ").name(name).append(" ON ").table(table);
    }
  }

  private record ForeignKeyConstraint(ForeignKey key) implements Clause {

    @Override
    public void write(ScriptWriter script) {
      script.append("CONSTRAINT ").name(key.name()).append(" FOREIGN KEY (").names(key.columns())
          .append(") REFERENCES ").table(key.table()).append(" (").names(key.referencedColumns()).append(")")
          .append(key.onDelete().withoutRestrict().clause("ON DELETE"))
          .append(key.onUpdate().withoutRestrict().clause("ON UPDATE"));
    }
  }

  @Override
  public List<Command> renameCheck(TableTransition table, Check origin, Check target) {
    return List.of(new SqlServerRename(ddl.dialect().quote(table.name().withName(origin.name())), target.name(),
        ", N'OBJECT'"));
  }
}
