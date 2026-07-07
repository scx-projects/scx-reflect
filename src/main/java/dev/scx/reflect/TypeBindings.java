package dev.scx.reflect;

import java.lang.reflect.TypeVariable;
import java.util.Map;

/// TypeBindings
///
/// @author scx567888
public sealed interface TypeBindings extends Iterable<Map.Entry<TypeVariable<?>, TypeRange>> permits TypeBindingsImpl {

    TypeRange range(TypeVariable<?> typeVariable);

    TypeRange range(String name);

    TypeRange range(int index);

    TypeVariable<?>[] typeVariables();

    TypeRange[] typeRanges();

    int size();

    default TypeInfo get(TypeVariable<?> typeVariable) {
        var range = range(typeVariable);
        return range != null ? range.type() : null;
    }

    default TypeInfo get(String name) {
        var range = range(name);
        return range != null ? range.type() : null;
    }

    default TypeInfo get(int index) {
        var range = range(index);
        return range != null ? range.type() : null;
    }

    default boolean isEmpty() {
        return size() == 0;
    }

}
