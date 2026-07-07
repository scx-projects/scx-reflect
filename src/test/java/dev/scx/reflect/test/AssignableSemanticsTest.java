package dev.scx.reflect.test;

import dev.scx.reflect.ScxReflect;
import dev.scx.reflect.TypeInfo;
import dev.scx.reflect.TypeReference;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AssignableSemanticsTest {

    public static void main(String[] args) {
        normal_class_assignable_should_work();
        primitive_assignable_should_be_exact_only();
        array_assignable_should_work();
        generic_array_assignable_should_delegate_to_component_type();
        exact_generic_should_be_invariant();
        extends_wildcard_should_be_covariant();
        super_wildcard_should_be_contravariant();
        unbounded_wildcard_should_accept_valid_bound();
        raw_target_should_accept_any_generic_source();
        raw_source_should_not_satisfy_generic_target();
        wildcard_source_should_be_checked_as_range();
        single_type_variable_forwarding_should_work();
        multi_level_type_variable_forwarding_should_work();
        multi_variable_reordering_should_work();
        interface_generic_assignable_should_work();
        interface_multi_level_forwarding_should_work();
        inner_class_declaring_bindings_should_be_checked();
        nested_parameterized_type_should_work();
        testNode();
    }

    // ---------------------------------------------------------------------
    // normal class
    // ---------------------------------------------------------------------

    @Test
    public static void normal_class_assignable_should_work() {
        assertAssignable(BaseModel.class, User.class, true);
        assertAssignable(User.class, BaseModel.class, false);
        assertAssignable(Object.class, User.class, true);
        assertAssignable(User.class, Admin.class, true);
        assertAssignable(Admin.class, User.class, false);
        assertAssignable(Car.class, User.class, false);
    }

    // ---------------------------------------------------------------------
    // primitive
    // ---------------------------------------------------------------------

    @Test
    public static void primitive_assignable_should_be_exact_only() {
        assertAssignable(int.class, int.class, true);
        assertAssignable(long.class, long.class, true);

        // primitive widening 不支持
        assertAssignable(long.class, int.class, false);
        assertAssignable(int.class, long.class, false);

        // boxing / unboxing 不支持
        assertAssignable(Integer.class, int.class, false);
        assertAssignable(int.class, Integer.class, false);

        assertAssignable(Number.class, Integer.class, true);
        assertAssignable(Integer.class, Number.class, false);
    }

    // ---------------------------------------------------------------------
    // array
    // ---------------------------------------------------------------------

    @Test
    public static void array_assignable_should_work() {
        assertAssignable(Object[].class, String[].class, true);
        assertAssignable(String[].class, Object[].class, false);

        assertAssignable(BaseModel[].class, User[].class, true);
        assertAssignable(User[].class, BaseModel[].class, false);

        assertAssignable(Object.class, String[].class, true);

        // primitive array 不做 widening
        assertAssignable(int[].class, int[].class, true);
        assertAssignable(long[].class, int[].class, false);
        assertAssignable(Object.class, int[].class, true);
        assertAssignable(Object[].class, int[].class, false);
    }

    @Test
    public static void generic_array_assignable_should_delegate_to_component_type() {
        assertAssignable(
            new TypeReference<BaseService<? extends User>[]>() {},
            new TypeReference<BaseService<User>[]>() {},
            true
        );

        assertAssignable(
            new TypeReference<BaseService<? extends BaseModel>[]>() {},
            new TypeReference<BaseService<User>[]>() {},
            true
        );

        assertAssignable(
            new TypeReference<BaseService<Car>[]>() {},
            new TypeReference<BaseService<User>[]>() {},
            false
        );

        assertAssignable(
            new TypeReference<BaseService<User>[]>() {},
            new TypeReference<BaseService<? extends User>[]>() {},
            false
        );
    }

    // ---------------------------------------------------------------------
    // exact generic
    // ---------------------------------------------------------------------

    @Test
    public static void exact_generic_should_be_invariant() {
        assertAssignable(
            new TypeReference<BaseService<User>>() {},
            new TypeReference<BaseService<User>>() {},
            true
        );

        assertAssignable(
            new TypeReference<BaseService<BaseModel>>() {},
            new TypeReference<BaseService<User>>() {},
            false
        );

        assertAssignable(
            new TypeReference<BaseService<User>>() {},
            new TypeReference<BaseService<BaseModel>>() {},
            false
        );

        assertAssignable(
            new TypeReference<BaseService<Car>>() {},
            new TypeReference<BaseService<User>>() {},
            false
        );

        assertAssignable(
            new TypeReference<BaseService<User>>() {},
            new TypeReference<BaseService<Admin>>() {},
            false
        );

        // exact target 不应该接受 wildcard source
        assertAssignable(
            new TypeReference<BaseService<User>>() {},
            new TypeReference<BaseService<? extends User>>() {},
            false
        );

        assertAssignable(
            new TypeReference<BaseService<User>>() {},
            new TypeReference<BaseService<? super User>>() {},
            false
        );
    }

    // ---------------------------------------------------------------------
    // ? extends
    // ---------------------------------------------------------------------

    @Test
    public static void extends_wildcard_should_be_covariant() {
        var userService = ScxReflect.typeOf(UserService.class);

        assertAssignable(new TypeReference<BaseService<User>>() {}, userService, true);

        assertAssignable(new TypeReference<BaseService<? extends User>>() {}, userService, true);

        assertAssignable(new TypeReference<BaseService<? extends BaseModel>>() {}, userService, true);

        assertAssignable(new TypeReference<BaseService<? extends Car>>() {}, userService, false);

        assertAssignable(
            new TypeReference<BaseService<? extends User>>() {},
            new TypeReference<BaseService<Admin>>() {},
            true
        );

        assertAssignable(
            new TypeReference<BaseService<? extends Admin>>() {},
            new TypeReference<BaseService<User>>() {},
            false
        );

        assertAssignable(
            new TypeReference<BaseService<? extends BaseModel>>() {},
            new TypeReference<BaseService<Car>>() {},
            true
        );
    }

    // ---------------------------------------------------------------------
    // ? super
    // ---------------------------------------------------------------------

    @Test
    public static void super_wildcard_should_be_contravariant() {
        var userService = ScxReflect.typeOf(UserService.class);

        assertAssignable(new TypeReference<BaseService<? super User>>() {}, userService, true);

        assertAssignable(new TypeReference<BaseService<? super Car>>() {}, userService, false);

        // ? super User 应该接受 User 自己
        assertAssignable(
            new TypeReference<BaseService<? super User>>() {},
            new TypeReference<BaseService<User>>() {},
            true
        );

        // ? super User 应该接受 User 的父类型
        assertAssignable(
            new TypeReference<BaseService<? super User>>() {},
            new TypeReference<BaseService<BaseModel>>() {},
            true
        );

        // ? super User 不应该接受 User 的子类型
        assertAssignable(
            new TypeReference<BaseService<? super User>>() {},
            new TypeReference<BaseService<Admin>>() {},
            false
        );

        // ? super Admin 可以接受 User / BaseModel
        assertAssignable(
            new TypeReference<BaseService<? super Admin>>() {},
            new TypeReference<BaseService<User>>() {},
            true
        );

        assertAssignable(
            new TypeReference<BaseService<? super Admin>>() {},
            new TypeReference<BaseService<BaseModel>>() {},
            true
        );

        // ? super Admin 不应该接受无关类型
        assertAssignable(
            new TypeReference<BaseService<? super Admin>>() {},
            new TypeReference<BaseService<Car>>() {},
            false
        );
    }

    // ---------------------------------------------------------------------
    // ?
    // ---------------------------------------------------------------------

    @Test
    public static void unbounded_wildcard_should_accept_valid_bound() {
        var userService = ScxReflect.typeOf(UserService.class);

        assertAssignable(new TypeReference<BaseService<?>>() {}, userService, true);

        assertAssignable(
            new TypeReference<BaseService<?>>() {},
            new TypeReference<BaseService<User>>() {},
            true
        );

        assertAssignable(
            new TypeReference<BaseService<?>>() {},
            new TypeReference<BaseService<Car>>() {},
            true
        );

        assertAssignable(
            new TypeReference<Box<?>>() {},
            new TypeReference<Box<String>>() {},
            true
        );

        assertAssignable(
            new TypeReference<Box<?>>() {},
            new TypeReference<Box<Object>>() {},
            true
        );
    }

    // ---------------------------------------------------------------------
    // raw
    // ---------------------------------------------------------------------

    @Test
    public static void raw_target_should_accept_any_generic_source() {
        var userService = ScxReflect.typeOf(UserService.class);

        assertTrue(ScxReflect.typeOf(BaseService.class).isAssignableFrom(userService));

        assertAssignable(
            BaseService.class,
            new TypeReference<BaseService<User>>() {},
            true
        );

        assertAssignable(
            BaseService.class,
            new TypeReference<BaseService<? extends User>>() {},
            true
        );

        assertAssignable(
            BaseService.class,
            new TypeReference<BaseService<? super User>>() {},
            true
        );
    }

    @Test
    public static void raw_source_should_not_satisfy_generic_target() {
        assertAssignable(
            new TypeReference<BaseService<User>>() {},
            ScxReflect.typeOf(BaseService.class),
            false
        );

        assertAssignable(
            new TypeReference<BaseService<? extends User>>() {},
            ScxReflect.typeOf(BaseService.class),
            false
        );

        assertAssignable(
            new TypeReference<BaseService<? super User>>() {},
            ScxReflect.typeOf(BaseService.class),
            false
        );
    }

    // ---------------------------------------------------------------------
    // wildcard source
    // ---------------------------------------------------------------------

    @Test
    public static void wildcard_source_should_be_checked_as_range() {
        var sourceExtendsUser = ScxReflect.typeOf(new TypeReference<BaseService<? extends User>>() {});
        var sourceSuperUser = ScxReflect.typeOf(new TypeReference<BaseService<? super User>>() {});
        var sourceUnbounded = ScxReflect.typeOf(new TypeReference<BaseService<?>>() {});

        assertAssignable(new TypeReference<BaseService<? extends BaseModel>>() {}, sourceExtendsUser, true);
        assertAssignable(new TypeReference<BaseService<? extends User>>() {}, sourceExtendsUser, true);
        assertAssignable(new TypeReference<BaseService<User>>() {}, sourceExtendsUser, false);
        assertAssignable(new TypeReference<BaseService<? extends Car>>() {}, sourceExtendsUser, false);

        assertAssignable(new TypeReference<BaseService<? super Admin>>() {}, sourceSuperUser, true);
        assertAssignable(new TypeReference<BaseService<? super User>>() {}, sourceSuperUser, true);
        assertAssignable(new TypeReference<BaseService<User>>() {}, sourceSuperUser, false);
        assertAssignable(new TypeReference<BaseService<? super Car>>() {}, sourceSuperUser, false);

        assertAssignable(new TypeReference<BaseService<?>>() {}, sourceUnbounded, true);
        assertAssignable(new TypeReference<BaseService<? extends BaseModel>>() {}, sourceUnbounded, true);
        assertAssignable(new TypeReference<BaseService<User>>() {}, sourceUnbounded, false);
        assertAssignable(new TypeReference<BaseService<? extends User>>() {}, sourceUnbounded, false);
    }

    // ---------------------------------------------------------------------
    // type variable forwarding
    // ---------------------------------------------------------------------

    @Test
    public static void single_type_variable_forwarding_should_work() {
        // ForwardChild<X extends User> extends ForwardParent<X>
        // ForwardConcrete extends ForwardChild<Admin>
        var forwardConcrete = ScxReflect.typeOf(ForwardConcrete.class);

        assertAssignable(new TypeReference<ForwardParent<Admin>>() {}, forwardConcrete, true);

        assertAssignable(new TypeReference<ForwardParent<User>>() {}, forwardConcrete, false);

        assertAssignable(new TypeReference<ForwardParent<? extends User>>() {}, forwardConcrete, true);

        assertAssignable(new TypeReference<ForwardParent<? extends BaseModel>>() {}, forwardConcrete, true);

        assertAssignable(new TypeReference<ForwardParent<? extends Car>>() {}, forwardConcrete, false);

        assertAssignable(new TypeReference<ForwardParent<? super Admin>>() {}, forwardConcrete, true);

        assertAssignable(new TypeReference<ForwardParent<? super User>>() {}, forwardConcrete, false);
    }

    @Test
    public static void multi_level_type_variable_forwarding_should_work() {
        // Level3 extends Level2<Admin>
        // Level2<X extends User> extends Level1<X>
        // Level1<Y extends BaseModel> extends Root<Y>
        var source = ScxReflect.typeOf(Level3.class);

        assertAssignable(new TypeReference<Root<Admin>>() {}, source, true);

        assertAssignable(new TypeReference<Root<User>>() {}, source, false);

        assertAssignable(new TypeReference<Root<? extends User>>() {}, source, true);

        assertAssignable(new TypeReference<Root<? extends BaseModel>>() {}, source, true);

        assertAssignable(new TypeReference<Root<? super Admin>>() {}, source, true);

        assertAssignable(new TypeReference<Root<? super User>>() {}, source, false);
    }

    @Test
    public static void multi_variable_reordering_should_work() {
        // PairChild<X extends User, Y extends Car> extends PairParent<Y, X>
        // PairConcrete extends PairChild<Admin, SportsCar>
        var source = ScxReflect.typeOf(PairConcrete.class);

        assertAssignable(
            new TypeReference<PairParent<SportsCar, Admin>>() {},
            source,
            true
        );

        assertAssignable(
            new TypeReference<PairParent<Car, Admin>>() {},
            source,
            false
        );

        assertAssignable(
            new TypeReference<PairParent<? extends Car, ? extends User>>() {},
            source,
            true
        );

        assertAssignable(
            new TypeReference<PairParent<? super SportsCar, ? super Admin>>() {},
            source,
            true
        );

        assertAssignable(
            new TypeReference<PairParent<? extends User, ? extends Car>>() {},
            source,
            false
        );
    }

    // ---------------------------------------------------------------------
    // interface
    // ---------------------------------------------------------------------

    @Test
    public static void interface_generic_assignable_should_work() {
        var source = ScxReflect.typeOf(UserRepository.class);

        assertAssignable(new TypeReference<Repository<User>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<BaseModel>>() {}, source, false);

        assertAssignable(new TypeReference<Repository<? extends BaseModel>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<? extends User>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<? extends Car>>() {}, source, false);

        assertAssignable(new TypeReference<Repository<? super User>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<? super Car>>() {}, source, false);
    }

    @Test
    public static void interface_multi_level_forwarding_should_work() {
        // AdminRepository implements UserRepositoryInterface<Admin>
        // UserRepositoryInterface<X extends User> extends Repository<X>
        var source = ScxReflect.typeOf(AdminRepository.class);

        assertAssignable(new TypeReference<Repository<Admin>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<User>>() {}, source, false);

        assertAssignable(new TypeReference<Repository<? extends User>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<? extends BaseModel>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<? super Admin>>() {}, source, true);

        assertAssignable(new TypeReference<Repository<? super User>>() {}, source, false);
    }

    // ---------------------------------------------------------------------
    // inner class declaring bindings
    // ---------------------------------------------------------------------

    @Test
    public static void inner_class_declaring_bindings_should_be_checked() {
        var stringInner = ScxReflect.typeOf(new TypeReference<Outer<String>.Inner>() {});
        var numberInner = ScxReflect.typeOf(new TypeReference<Outer<Number>.Inner>() {});
        var integerInner = ScxReflect.typeOf(new TypeReference<Outer<Integer>.Inner>() {});
        var extendsCharSequenceInner = ScxReflect.typeOf(new TypeReference<Outer<? extends CharSequence>.Inner>() {});
        var superIntegerInner = ScxReflect.typeOf(new TypeReference<Outer<? super Integer>.Inner>() {});

        assertFalse(stringInner.isAssignableFrom(numberInner));

        assertTrue(extendsCharSequenceInner.isAssignableFrom(stringInner));
        assertFalse(stringInner.isAssignableFrom(extendsCharSequenceInner));

        assertTrue(superIntegerInner.isAssignableFrom(integerInner));
        assertTrue(superIntegerInner.isAssignableFrom(numberInner));
        assertFalse(superIntegerInner.isAssignableFrom(stringInner));
    }

    // ---------------------------------------------------------------------
    // nested parameterized type
    // ---------------------------------------------------------------------

    @Test
    public static void nested_parameterized_type_should_work() {
        var source = ScxReflect.typeOf(new TypeReference<Box<Box<User>>>() {});

        assertAssignable(
            new TypeReference<Box<Box<User>>>() {},
            source,
            true
        );

        // outer Box 是 invariant，所以这个应该 false
        assertAssignable(
            new TypeReference<Box<Box<BaseModel>>>() {},
            source,
            false
        );

        // 需要在外层也使用 wildcard
        assertAssignable(
            new TypeReference<Box<? extends Box<? extends BaseModel>>>() {},
            source,
            true
        );

        assertAssignable(
            new TypeReference<Box<? extends Box<? extends User>>>() {},
            source,
            true
        );

        assertAssignable(
            new TypeReference<Box<? extends Box<? extends Car>>>() {},
            source,
            false
        );

        assertAssignable(
            new TypeReference<Box<? super Box<User>>>() {},
            source,
            true
        );

        assertAssignable(
            new TypeReference<Box<? super Box<BaseModel>>>() {},
            source,
            false
        );
    }

    @Test
    public static void testNode() {
        var typeInfo1 = ScxReflect.typeOf(new TypeReference<Node<?>>() {});
        var typeInfo2 = ScxReflect.typeOf(new TypeReference<UserNode>() {});
        var assignableFrom = typeInfo1.isAssignableFrom(typeInfo2);
        assertTrue(assignableFrom);
    }

    // ---------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------

    private static void assertAssignable(Class<?> target, Class<?> source, boolean expected) {
        assertAssignable(ScxReflect.typeOf(target), ScxReflect.typeOf(source), expected);
    }

    private static void assertAssignable(Class<?> target, TypeReference<?> source, boolean expected) {
        assertAssignable(ScxReflect.typeOf(target), ScxReflect.typeOf(source), expected);
    }

    private static void assertAssignable(TypeReference<?> target, TypeReference<?> source, boolean expected) {
        assertAssignable(ScxReflect.typeOf(target), ScxReflect.typeOf(source), expected);
    }

    private static void assertAssignable(TypeReference<?> target, TypeInfo source, boolean expected) {
        assertAssignable(ScxReflect.typeOf(target), source, expected);
    }

    private static void assertAssignable(TypeInfo target, TypeInfo source, boolean expected) {
        var actual = target.isAssignableFrom(source);

        assertEquals(
            actual,
            expected,
            target + ".isAssignableFrom(" + source + ")"
        );
    }

    // ---------------------------------------------------------------------
    // test model
    // ---------------------------------------------------------------------

    static class Node<T extends Node<T>>{

        public T node;

    }

    static class UserNode extends Node<UserNode> {

    }

    public static class BaseModel {
    }

    public static class User extends BaseModel {
    }

    public static class Admin extends User {
    }

    public static class Car extends BaseModel {
    }

    public static class SportsCar extends Car {
    }

    public static class BaseService<T extends BaseModel> {
    }

    public static class UserService extends BaseService<User> {
    }

    public static class Box<T> {
    }

    // ---------------------------------------------------------------------
    // forwarding model
    // ---------------------------------------------------------------------

    public static class ForwardParent<T extends BaseModel> {
    }

    public static class ForwardChild<X extends User> extends ForwardParent<X> {
    }

    public static class ForwardConcrete extends ForwardChild<Admin> {
    }

    public static class Root<T extends BaseModel> {
    }

    public static class Level1<Y extends BaseModel> extends Root<Y> {
    }

    public static class Level2<X extends User> extends Level1<X> {
    }

    public static class Level3 extends Level2<Admin> {
    }

    public static class PairParent<A extends BaseModel, B extends BaseModel> {
    }

    public static class PairChild<X extends User, Y extends Car> extends PairParent<Y, X> {
    }

    public static class PairConcrete extends PairChild<Admin, SportsCar> {
    }

    // ---------------------------------------------------------------------
    // interface model
    // ---------------------------------------------------------------------

    public interface Repository<T extends BaseModel> {
    }

    public static class UserRepository implements Repository<User> {
    }

    public interface UserRepositoryInterface<X extends User> extends Repository<X> {
    }

    public static class AdminRepository implements UserRepositoryInterface<Admin> {
    }

    // ---------------------------------------------------------------------
    // inner class model
    // ---------------------------------------------------------------------

    public static class Outer<T> {

        public class Inner {

            T value;

        }

    }

}
