package ukma.automatization.processor;

import ukma.automatization.analytics.AnalyticsSender;
import ukma.automatization.analytics.SendAnalytics;

import javax.annotation.processing.*;
import javax.lang.model.element.*;
import javax.tools.JavaFileObject;
import java.io.Writer;
import java.util.Set;

@SupportedAnnotationTypes({
    "ukma.automatization.analytics.AnalyticsSender",
    "ukma.automatization.analytics.SendAnalytics"
})
public class AnalyticsProcessor extends AbstractProcessor {

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        Set<? extends Element> senders = roundEnv.getElementsAnnotatedWith(AnalyticsSender.class);

        if (senders.isEmpty()) return true;

        String senderClass = ((TypeElement) senders.iterator().next()).getQualifiedName().toString();

        try {
            JavaFileObject file = processingEnv.getFiler().createSourceFile("ukma.automatization.generated.GeneratedAnalyticsAspect");

            try (Writer w = file.openWriter()) {
                w.write("""
                        package ukma.automatization.generated;

                        import jakarta.servlet.http.HttpServletRequest;
                        import org.aspectj.lang.annotation.*;
                        import org.springframework.stereotype.Component;
                        import ukma.automatization.analytics.RuntimeAnalytics;

                        import java.lang.reflect.Method;

                        @Aspect
                        @Component
                        @RuntimeAnalytics
                        public class GeneratedAnalyticsAspect {

                            private final HttpServletRequest request;

                            public GeneratedAnalyticsAspect(HttpServletRequest request) {
                                this.request = request;
                            }
                        """);

                for (Element e : roundEnv.getElementsAnnotatedWith(SendAnalytics.class)) {
                    ExecutableElement m = (ExecutableElement) e;
                    TypeElement c = (TypeElement) m.getEnclosingElement();

                    String classFullName = c.getQualifiedName().toString();
                    String className = c.getSimpleName().toString();
                    String methodName = m.getSimpleName().toString();

                    w.write("""
                            
                            @Before("execution(* %s.%s(..))")
                            public void %s() {
                                try {
                                    Class<?> clazz = Class.forName("%s");
                                    Object sender = clazz.getDeclaredConstructor().newInstance();
                                    Method method = clazz.getMethod("send", HttpServletRequest.class);
                                    method.invoke(sender, request);
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }
                            }
                            """.formatted(
                            classFullName,
                            methodName,
                            className + "__" + methodName + "Analytics",
                            senderClass
                    ));
                }
                w.write("\n}\n");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return true;
    }
}