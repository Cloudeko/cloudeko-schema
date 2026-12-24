package dev.cloudeko.schema.change;

/**
 * A change of an enum type, which the columns of several tables can share. A dialect with enum types, such as
 * PostgreSQL, creates, moves, changes and drops the type. Other dialects write each enum column with its own type.
 */
public sealed interface TypeChange extends Change permits CreateEnumType, MoveEnumType, AlterEnumType, DropEnumType {
}
