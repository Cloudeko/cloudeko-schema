package dev.cloudeko.schema.type;

import com.fasterxml.jackson.annotation.JsonValue;
import dev.cloudeko.schema.InvalidSchemaException;
import dev.cloudeko.schema.Namespace;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * An enum: a column that holds one of a list of values. The column stores the value names or the value numbers. Each
 * dialect writes the type its own way: PostgreSQL has a native enum type of each enum that stores names, which the
 * columns of the enum share, MariaDB writes {@code ENUM(...)}, and SQL Server and SQLite write text with a check. A
 * column that stores numbers is an integer with a check on every dialect.
 *
 * @param namespace the namespace of the enum, which is the namespace of its table. A dialect that has enum types
 * creates the type there.
 * @param name the name of the enum, such as {@code order_state}, which also names the type of a dialect that has enum
 * types. The enum columns of a namespace with this name have the same values.
 * @param values the values of the enum, in their order, each number and each name once
 * @param storage what the column stores of each value
 */
public record EnumType(Namespace.Name namespace, String name, List<Value> values, Storage storage) implements Type {

  private static final int MAX_LENGTH = 63;

  public EnumType {
    namespace = namespace == null ? Namespace.Name.DEFAULT : namespace;
    if (name == null || name.isBlank()) {
      throw new InvalidSchemaException("An enum type has no name.");
    }
    if (name.length() > MAX_LENGTH) {
      throw new InvalidSchemaException("The enum name " + name + " is longer than " + MAX_LENGTH + " characters.");
    }
    values = values == null ? List.of() : List.copyOf(values);
    storage = storage == null ? Storage.NAME : storage;
    if (values.isEmpty()) {
      throw new InvalidSchemaException("The enum " + name + " has no values.");
    }
    Set<Integer> numbers = new HashSet<>();
    Set<String> names = new HashSet<>();
    for (Value value : values) {
      if (!numbers.add(value.number()) || !names.add(value.name())) {
        throw new InvalidSchemaException("The enum " + name + " has the value " + value.number() + " " + value.name()
            + " twice.");
      }
      if (value.name().length() > MAX_LENGTH) {
        throw new InvalidSchemaException("The enum value " + name + "." + value.name() + " is longer than "
            + MAX_LENGTH + " characters.");
      }
    }
  }

  /**
   * Gives an enum in the default namespace.
   *
   * @param name the name of the enum
   * @param values the values of the enum, in their order
   * @param storage what the column stores of each value
   */
  public EnumType(String name, List<Value> values, Storage storage) {
    this(Namespace.Name.DEFAULT, name, values, storage);
  }

  /**
   * Gives the same enum in another namespace.
   *
   * @param namespace the namespace
   * @return the enum
   */
  public EnumType inNamespace(Namespace.Name namespace) {
    return new EnumType(namespace, name, values, storage);
  }

  /**
   * Tells if another enum has the namespace and the name of this one, whatever its values.
   *
   * @param other the other enum
   * @return true for the same namespace and name
   */
  public boolean hasNameOf(EnumType other) {
    return namespace.equals(other.namespace) && name.equals(other.name);
  }

  /**
   * Gives what the column stores of each value.
   *
   * @return the value names or the value numbers, as text, in their order
   */
  public List<String> literals() {
    return values.stream().map(storage::literal).toList();
  }

  /**
   * Gives the values that keep their number in this enum but have another name than in an earlier version of it.
   *
   * @param origin the earlier version of the enum
   * @return the renames, in the order of this enum
   */
  public List<Rename> renames(EnumType origin) {
    return values.stream().flatMap(value -> origin.values.stream()
        .filter(originValue -> originValue.number() == value.number() && !originValue.name().equals(value.name()))
        .map(originValue -> new Rename(originValue.name(), value.name()))).toList();
  }

  /**
   * Compares this enum with another object. An enum that stores numbers equals an enum with the same name and the same
   * value numbers, whatever the value names and the namespace, because the column holds only the numbers. So renaming
   * such a value is no change of the column.
   *
   * @param other the other object
   * @return true for an equal enum
   */
  @Override
  public boolean equals(Object other) {
    return other instanceof EnumType type && name.equals(type.name) && storage == type.storage
        && storage.select(namespace.equals(type.namespace), true)
        && storage.select(values, numbers()).equals(storage.select(type.values, type.numbers()));
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, storage, storage.select(values, numbers()));
  }

  /**
   * Tells if this enum holds every value of an earlier enum: it stores the values the same way, and has every value
   * number of the earlier enum, under its name or a new one.
   *
   * @param origin the earlier type
   * @return true if every value of the earlier type fits
   */
  @Override
  public boolean isAssignableFrom(Type origin) {
    return origin instanceof EnumType type && storage == type.storage && numbers().containsAll(type.numbers());
  }

  private List<Integer> numbers() {
    return values.stream().map(Value::number).toList();
  }

  @Override
  public String zero() {
    return literals().getFirst();
  }

  @Override
  public boolean accepts(String value) {
    return literals().contains(value);
  }

  @Override
  public String example() {
    return zero();
  }

  @Override
  public String toString() {
    return "enum " + namespace.map(text -> text + "." + name, () -> name);
  }

  /**
   * A value of an enum.
   *
   * @param number the value number
   * @param name the value name
   */
  public record Value(int number, String name) {

    public Value {
      if (name == null || name.isBlank()) {
        throw new InvalidSchemaException("The enum value " + number + " has no name.");
      }
    }
  }

  /**
   * A value that keeps its number but gets another name.
   *
   * @param origin the name before
   * @param target the name after
   */
  public record Rename(String origin, String target) {
  }

  /** What an enum column stores of each value. */
  public enum Storage {
    /** The value name, such as {@code STATE_OPEN}. */
    NAME {
      @Override
      public String literal(Value value) {
        return value.name();
      }

      @Override
      public <T> T select(T name, T number) {
        return name;
      }
    },
    /** The value number, such as {@code 1}. */
    NUMBER {
      @Override
      public String literal(Value value) {
        return String.valueOf(value.number());
      }

      @Override
      public <T> T select(T name, T number) {
        return number;
      }
    };

    /**
     * Gives what the column stores of a value.
     *
     * @param value the value
     * @return the name or the number, as text
     */
    public abstract String literal(Value value);

    /**
     * Gives one of two values, by the storage.
     *
     * @param name the value for a column that stores names
     * @param number the value for a column that stores numbers
     * @param <T> the type of the values
     * @return the value of this storage
     */
    public abstract <T> T select(T name, T number);

    @JsonValue
    @Override
    public String toString() {
      return name().toLowerCase(Locale.ROOT);
    }
  }
}
