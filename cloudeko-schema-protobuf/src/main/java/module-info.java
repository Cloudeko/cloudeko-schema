module dev.cloudeko.schema.protobuf {
  requires transitive dev.cloudeko.schema;
  requires transitive com.google.protobuf;
  requires dev.cloudeko.aip.cel;

  exports dev.cloudeko.schema.protobuf;
}
