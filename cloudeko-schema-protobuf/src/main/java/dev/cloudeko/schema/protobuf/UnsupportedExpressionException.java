package dev.cloudeko.schema.protobuf;

import dev.cloudeko.schema.InvalidSchemaException;

final class UnsupportedExpressionException extends InvalidSchemaException {

  UnsupportedExpressionException(CelTranslation translation, String reason) {
    super("The expression '" + translation.text() + "' is not valid: " + reason + ".");
  }
}
