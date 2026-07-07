package dev.scx.reflect;

/// ExecutableInfo
///
/// @author scx567888
public sealed interface ExecutableInfo extends MemberInfo permits ConstructorInfo, MethodInfo {

    ParameterInfo[] parameters();

}
