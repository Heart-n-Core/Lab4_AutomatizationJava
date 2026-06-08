package ukma.automatization;

import jakarta.annotation.PostConstruct;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import ukma.automatization.processor.ReflectionAnalyticsProcessor;

import java.util.Collection;

@Component
public class AnalyticsRunner {

    private final ApplicationContext context;

    public AnalyticsRunner(ApplicationContext context) {
        this.context = context;
    }

    @PostConstruct
    public void run() {
        Collection<Object> beans = context.getBeansOfType(Object.class).values();
        new ReflectionAnalyticsProcessor().process(beans);
    }
}
