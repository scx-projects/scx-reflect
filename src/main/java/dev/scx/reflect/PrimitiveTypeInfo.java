package dev.scx.reflect;

/// PrimitiveTypeInfo
///
/// @author scx567888
public sealed interface PrimitiveTypeInfo extends TypeInfo permits PrimitiveTypeInfoImpl {

    @Override
    default boolean isRaw() {
        return true;
    }

    @Override
    default boolean isAssignableFrom(TypeInfo typeInfo) {
        if (!(typeInfo instanceof PrimitiveTypeInfo primitiveTypeInfo)) {
            return false;
        }
        return rawClass() == primitiveTypeInfo.rawClass();
    }

}
