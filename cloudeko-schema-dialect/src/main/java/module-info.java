module dev.cloudeko.schema {
  requires transitive com.fasterxml.jackson.databind;

  exports dev.cloudeko.schema;
  exports dev.cloudeko.schema.attribute;
  exports dev.cloudeko.schema.change;
  exports dev.cloudeko.schema.command;
  exports dev.cloudeko.schema.expression;
  exports dev.cloudeko.schema.migration;
  exports dev.cloudeko.schema.type;

  opens dev.cloudeko.schema to com.fasterxml.jackson.databind;
  opens dev.cloudeko.schema.attribute to com.fasterxml.jackson.databind;
  opens dev.cloudeko.schema.change to com.fasterxml.jackson.databind;
  opens dev.cloudeko.schema.expression to com.fasterxml.jackson.databind;
  opens dev.cloudeko.schema.migration to com.fasterxml.jackson.databind;
  opens dev.cloudeko.schema.type to com.fasterxml.jackson.databind;

  uses dev.cloudeko.schema.Dialect;
}
