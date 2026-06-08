package ukma.automatization;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ukma.automatization.analytics.SendAnalytics;

@RestController
@RequestMapping
public class ControllerAlfa {

    @GetMapping("/ping")
    @SendAnalytics
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    @PostMapping("/hello")
    @SendAnalytics
    public ResponseEntity<String> sayHello(@RequestParam(required = true) String username) {
        return ResponseEntity.ok("Hello " + username);
    }
}
