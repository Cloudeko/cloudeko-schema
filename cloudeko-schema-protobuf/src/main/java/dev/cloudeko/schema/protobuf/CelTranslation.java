package dev.cloudeko.schema.protobuf;

import dev.cloudeko.aip.cel.Scope;
import dev.cloudeko.aip.cel.Type.Scalar;
import dev.cloudeko.aip.cel.expression.Expression;
import dev.cloudeko.schema.expression.Arithmetic;
import dev.cloudeko.schema.expression.ColumnReference;
import dev.cloudeko.schema.expression.Comparison;
import dev.cloudeko.schema.expression.Conditional;
import dev.cloudeko.schema.expression.ForeignColumn;
import dev.cloudeko.schema.expression.In;
import dev.cloudeko.schema.expression.IsNull;
import dev.cloudeko.schema.expression.Literal;
import dev.cloudeko.schema.expression.Logic;
import dev.cloudeko.schema.expression.Negative;
import dev.cloudeko.schema.expression.Row;
import dev.cloudeko.schema.expression.SqlExpression;
import dev.cloudeko.schema.type.BooleanType;
import dev.cloudeko.schema.type.BytesType;
import dev.cloudeko.schema.type.FloatType;
import dev.cloudeko.schema.type.IntegerType;
import dev.cloudeko.schema.type.TextType;
import dev.cloudeko.schema.type.TimestampType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

record CelTranslation(String text, Map<String, CelTable.Link> links) {

  SqlExpression expression(Expression node) {
    if (node.type() == Scalar.DURATION) {
      throw new UnsupportedExpressionException(this, "durations are not supported in an expression yet");
    }
    return switch (node) {
      case Expression.Literal literal -> literal(literal.value());
      case Expression.FieldReference field -> column(field);
      case Expression.Related.Value value -> expression(value.body());
      case Expression.Presence presence -> new IsNull(expression(presence.operand())).negate();
      case Expression.Not not -> expression(not.operand()).negate();
      case Expression.Negative negative -> new Negative(expression(negative.operand()));
      case Expression.BinaryOperation binary -> binary(binary);
      case Expression.Conditional conditional -> new Conditional(expression(conditional.condition()),
          expression(conditional.then()), expression(conditional.otherwise()));
      case Expression.Membership membership -> membership(membership);
      case Expression.FunctionCall call -> call(call);
      case Expression.StringMatch _ ->
        throw new UnsupportedExpressionException(this,
            "startsWith(), endsWith() and contains() are not supported in an expression yet");
      default -> throw new UnsupportedExpressionException(this,
          "an expression reads only the fields of its table, not lists, maps, messages,"
              + " parameters or related rows");
    };
  }

  private SqlExpression literal(Object value) {
    return switch (value) {
      case Boolean bool -> new Literal(new BooleanType(), bool.toString());
      case Long number -> new Literal(new IntegerType(IntegerType.Size.INT64), number.toString());
      case Double number -> new Literal(new FloatType(FloatType.Size.FLOAT64),
          BigDecimal.valueOf(number).toPlainString());
      case String string -> new Literal(TextType.unlimited(), string);
      case byte[] bytes -> new Literal(BytesType.unlimited(), HexFormat.of().formatHex(bytes));
      case Instant instant -> new Literal(new TimestampType(), instant.toString());
      default -> throw new UnsupportedExpressionException(this, "the constant " + value + " is not supported in an expression");
    };
  }

  private SqlExpression column(Expression.FieldReference field) {
    String column = field.field().column();
    return switch (field.row()) {
      case Expression.Row.Related(String name, Scope.Edge edge, Expression.Row from) -> new ForeignColumn(
          new ColumnReference(edge.column(), row(from)), links.get(name).table(), edge.targetColumn(), column);
      default -> new ColumnReference(column, row(field.row()));
    };
  }

  private Row row(Expression.Row row) {
    return switch (row) {
      case Expression.Row.Current _ -> Row.CURRENT;
      case Expression.Row.Named(String name) -> Row.valueOf(name.toUpperCase(Locale.ROOT));
      case Expression.Row.Related _ -> throw new UnsupportedExpressionException(this, "an expression reads the rows"
          + " that a key of its table references, not the rows that their keys reference");
    };
  }

  private SqlExpression binary(Expression.BinaryOperation binary) {
    SqlExpression left = expression(binary.left());
    SqlExpression right = expression(binary.right());
    return switch (binary.operator()) {
      case AND -> new Logic(Logic.Operator.AND, left, right);
      case OR -> new Logic(Logic.Operator.OR, left, right);
      case EQUALS -> new Comparison(Comparison.Operator.EQUALS, left, right);
      case NOT_EQUALS -> new Comparison(Comparison.Operator.NOT_EQUALS, left, right);
      case LESS -> new Comparison(Comparison.Operator.LESS, left, right);
      case LESS_EQUALS -> new Comparison(Comparison.Operator.LESS_EQUALS, left, right);
      case GREATER -> new Comparison(Comparison.Operator.GREATER, left, right);
      case GREATER_EQUALS -> new Comparison(Comparison.Operator.GREATER_EQUALS, left, right);
      case ADD -> new Arithmetic(binary.type() == Scalar.STRING ? Arithmetic.Operator.CONCAT
          : Arithmetic.Operator.ADD, left, right);
      case SUBTRACT -> new Arithmetic(Arithmetic.Operator.SUBTRACT, left, right);
      case MULTIPLY -> new Arithmetic(Arithmetic.Operator.MULTIPLY, left, right);
      case DIVIDE -> new Arithmetic(binary.type() == Scalar.INT ? Arithmetic.Operator.INTEGER_DIVIDE
          : Arithmetic.Operator.DIVIDE, left, right);
      case MODULO -> new Arithmetic(Arithmetic.Operator.MODULO, left, right);
    };
  }

  private SqlExpression membership(Expression.Membership membership) {
    if (!(membership.collection() instanceof Expression.ListLiteral(List<Expression> elements, _, _))) {
      throw new UnsupportedExpressionException(this, "'in' takes a list of values, as in state in ['OPEN', 'PAID']");
    }
    return new In(expression(membership.element()), elements.stream().map(this::expression).toList());
  }

  private SqlExpression call(Expression.FunctionCall call) {
    if (!(call.function() instanceof CelFunction function)) {
      throw new UnsupportedExpressionException(this,
          "the function " + call.function().name() + "() is not supported in an expression");
    }
    return function.expression(call, this);
  }
}
