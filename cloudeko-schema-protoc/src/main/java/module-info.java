module dev.cloudeko.schema.protoc {
  requires dev.cloudeko.schema.protobuf;
  requires info.picocli;

  opens dev.cloudeko.schema.protoc to info.picocli;
}
