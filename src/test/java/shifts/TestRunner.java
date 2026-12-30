package shifts;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Minimal test runner: runs every public no-argument method whose name starts with "test"
 * in each test class and exits with code 1 if any of them fails.
 */
public final class TestRunner {
    private static final List<Class<?>> CLASSES = List.of(
            ModelTest.class, CsvLoaderTest.class, SchedulerTest.class, ReportTest.class, MainTest.class);

    public static void main(String[] args) throws Exception {
        int passed = 0;
        int failed = 0;
        for (Class<?> c : CLASSES) {
            Object instance = c.getDeclaredConstructor().newInstance();
            Method[] methods = c.getDeclaredMethods();
            Arrays.sort(methods, Comparator.comparing(Method::getName));
            for (Method m : methods) {
                if (!m.getName().startsWith("test") || m.getParameterCount() != 0) {
                    continue;
                }
                String label = c.getSimpleName() + "." + m.getName();
                try {
                    m.invoke(instance);
                    passed++;
                    System.out.println("PASS " + label);
                } catch (InvocationTargetException e) {
                    failed++;
                    System.out.println("FAIL " + label + " -> " + e.getCause());
                }
            }
        }
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
