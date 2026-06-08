package ukma.automatization;

import jakarta.servlet.http.HttpServletRequest;
import ukma.automatization.analytics.AnalyticsSender;

@AnalyticsSender
public class MySender {
    public void send(HttpServletRequest request) {
        RequestInfo requestInfo = new RequestInfo(request);
        System.out.println(requestInfo);
    }
}
