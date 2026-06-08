package ukma.automatization;

import jakarta.servlet.http.HttpServletRequest;
import lombok.*;

@Getter
@Setter
@ToString
public class RequestInfo {

    private String httpMethod;
    private String fullUrl;
    private String userAgent;
    private String authorization;
    private String ipAddress;

    public RequestInfo(HttpServletRequest request) {
        this.httpMethod = request.getMethod();
        this.fullUrl = buildFullUrl(request);
        this.userAgent = request.getHeader("User-Agent");
        this.authorization = request.getHeader("Authorization");
        this.ipAddress = resolveClientIp(request);
    }

    private String buildFullUrl(HttpServletRequest request) {
        StringBuilder url = new StringBuilder(request.getRequestURL());
        String queryString = request.getQueryString();
        if (queryString != null && !queryString.isEmpty()) {
            url.append("?").append(queryString);
        }
        return url.toString();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}