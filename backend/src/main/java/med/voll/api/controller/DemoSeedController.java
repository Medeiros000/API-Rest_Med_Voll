package med.voll.api.controller;

import med.voll.api.domain.demo.DemoSeedResponse;
import med.voll.api.service.DemoSeedService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seed")
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoSeedController {

    private final DemoSeedService demoSeedService;

    public DemoSeedController(DemoSeedService demoSeedService) {
        this.demoSeedService = demoSeedService;
    }

    @GetMapping
    public DemoSeedResponse status() {
        return demoSeedService.status();
    }

    @PostMapping
    public DemoSeedResponse seed() {
        return demoSeedService.seed();
    }

    @DeleteMapping
    public DemoSeedResponse clear() {
        return demoSeedService.clear();
    }
}
