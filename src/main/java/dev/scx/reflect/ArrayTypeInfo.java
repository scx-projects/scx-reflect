package dev.scx.reflect;

import java.lang.reflect.Array;

/// ArrayTypeInfo
///
/// @author scx567888
public sealed interface ArrayTypeInfo extends TypeInfo permits ArrayTypeInfoImpl {

    TypeInfo componentType();

    default Object newArray(int length) {
        return Array.newInstance(componentType().rawClass(), length);
    }

    @Override
    default boolean isRaw() {
        return componentType().isRaw();
    }

    @Override
    default boolean isAssignableFrom(TypeInfo typeInfo) {
        if (!(typeInfo instanceof ArrayTypeInfo arrayTypeInfo)) {
            return false;
        }
        return componentType().isAssignableFrom(arrayTypeInfo.componentType());
    }

}
