package dev.scx.reflect;

/// 类型区间
///
/// lowerBound <= actual type <= upperBound
///
/// lowerBound(下界) 可以为 null
/// upperBound(上界) 永不为 null
///
/// 该类只建模简单的上下界关系, 不引入完整的类型约束方程求解.
/// 因此它不会精确建模递归泛型边界, 例如 F-bounded polymorphism:
///
/// ```java
/// T extends Comparable<T>
/// E extends Enum<E>
/// ```
///
/// 换句话说, 这里关心的是 "类型是否落在某个上下界区间内",
/// 而不是求解类型变量之间的递归依赖关系.
///
/// @author scx567888
public record TypeRange(TypeInfo lowerBound, TypeInfo upperBound) {

    /// 投影类型 默认使用 upperBound
    public TypeInfo type() {
        return upperBound;
    }

    /// 当前类型区间 是否包含 传入的类型区间
    public boolean contains(TypeRange typeRange) {
        return lowerBoundContains(typeRange) && upperBoundContains(typeRange);
    }

    public boolean lowerBoundContains(TypeRange typeRange) {
        // this 没有下界, 表示可以接受任意更小的下界
        if (lowerBound == null) {
            return true;
        }
        // this 有下界, 但是 source 没有下界
        // 说明 source 范围比 this 更宽, this 不能包含 source
        if (typeRange.lowerBound == null) {
            return false;
        }
        return typeRange.lowerBound.isAssignableFrom(lowerBound);
    }

    public boolean upperBoundContains(TypeRange typeRange) {
        return upperBound.isAssignableFrom(typeRange.upperBound);
    }

    @Override
    public String toString() {
        if (lowerBound == null) {
            return "? extends " + upperBound;
        }
        if (lowerBound == upperBound) {
            return upperBound.toString();
        }
        return "? super " + lowerBound;
    }

}
