package dev.scx.reflect;

/// AccessModifierOwner
///
/// @author scx567888
public sealed interface AccessModifierOwner permits MemberInfo, ClassInfo {

    AccessModifier accessModifier();

}
