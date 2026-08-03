package com.siberanka.itemsengine.bridge;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ReflectionSupport {
    // ClassValue keeps method discovery off hot paths without retaining a disabled plugin classloader.
    private static final ClassValue<Map<LookupKey, List<Method>>> METHODS = new ClassValue<>() {
        @Override
        protected Map<LookupKey, List<Method>> computeValue(Class<?> type) {
            Map<LookupKey, List<Method>> grouped = new HashMap<>();
            for (Method method : type.getMethods()) {
                LookupKey key = new LookupKey(
                        method.getName(), Modifier.isStatic(method.getModifiers()), method.getParameterCount());
                grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(method);
            }
            grouped.replaceAll((ignored, methods) -> List.copyOf(methods));
            return Map.copyOf(grouped);
        }
    };

    private ReflectionSupport() {}

    static Object invokeStatic(Class<?> type, String name, Object... arguments) {
        return invoke(null, findMethod(type, name, true, arguments), arguments);
    }

    static Object invokeInstance(Object receiver, String name, Object... arguments) {
        if (receiver == null) {
            return null;
        }
        return invoke(receiver, findMethod(receiver.getClass(), name, false, arguments), arguments);
    }

    static Object invokeFirst(Object receiver, String... names) {
        for (String name : names) {
            try {
                Object value = invokeInstance(receiver, name);
                if (value != null) {
                    return value;
                }
            } catch (BridgeAccessException ignored) {
                // API generations use different accessor names; try the next known stable spelling.
            }
        }
        return null;
    }

    static boolean hasMethod(Class<?> type, String name, int parameterCount) {
        return METHODS.get(type).containsKey(new LookupKey(name, true, parameterCount))
                || METHODS.get(type).containsKey(new LookupKey(name, false, parameterCount));
    }

    private static Method findMethod(
            Class<?> type, String name, boolean requireStatic, Object[] arguments) {
        List<Method> candidates = METHODS.get(type)
                .getOrDefault(new LookupKey(name, requireStatic, arguments.length), List.of());
        for (Method method : candidates) {
            if (compatible(method.getParameterTypes(), arguments)) {
                return method;
            }
        }
        throw new BridgeAccessException("Compatible method not found: " + type.getName() + '#' + name);
    }

    private static boolean compatible(Class<?>[] parameterTypes, Object[] arguments) {
        for (int index = 0; index < parameterTypes.length; index++) {
            Object argument = arguments[index];
            if (argument == null) {
                if (parameterTypes[index].isPrimitive()) {
                    return false;
                }
                continue;
            }
            Class<?> expected = wrap(parameterTypes[index]);
            if (!expected.isAssignableFrom(argument.getClass())) {
                return false;
            }
        }
        return true;
    }

    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == boolean.class) { return Boolean.class; }
        if (type == byte.class) { return Byte.class; }
        if (type == short.class) { return Short.class; }
        if (type == int.class) { return Integer.class; }
        if (type == long.class) { return Long.class; }
        if (type == float.class) { return Float.class; }
        if (type == double.class) { return Double.class; }
        if (type == char.class) { return Character.class; }
        return Void.class;
    }

    private static Object invoke(Object receiver, Method method, Object[] arguments) {
        try {
            return method.invoke(receiver, arguments);
        } catch (IllegalAccessException exception) {
            throw new BridgeAccessException("Cannot access " + method, exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new BridgeAccessException("CraftEngine call failed: " + method, cause);
        }
    }

    static final class BridgeAccessException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        BridgeAccessException(String message) {
            super(message);
        }

        BridgeAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private record LookupKey(String name, boolean isStatic, int parameterCount) {}
}
