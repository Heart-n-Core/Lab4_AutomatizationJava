package ukma.automatization.processor;

import java.lang.reflect.Method;
import java.util.Collection;

public class ReflectionAnalyticsProcessor {

    public void process(Collection<Object> objects) {
        for (Object obj : objects) {
            Class<?> clazz = obj.getClass();

            Class<?> targetClass = resolveClass(clazz);

            if (!targetClass.isAnnotationPresent(ukma.automatization.analytics.RuntimeAnalytics.class)) {
                continue;
            }

            Method[] methods = targetClass.getDeclaredMethods();

            int methodCount = methods.length;

            System.out.println("Class: " + targetClass.getName());
            System.out.println("Method count: " + methodCount);

            for (Method method : methods) {
                System.out.println("  method: " + method.getName());
            }
        }
    }

    private Class<?> resolveClass(Class<?> clazz) {
        Class<?> current = clazz;

        while (current != null && current.getName().contains("$$")) {
            current = current.getSuperclass();
        }

        return (current != null) ? current : clazz;
    }
}