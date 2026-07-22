package com.omnicare.api;

import com.omnicare.api.ApiModels.*;
import com.omnicare.persistence.OmniCareService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api")
public class DashboardController {
    private final OmniCareService service; public DashboardController(OmniCareService service){this.service=service;}
    @GetMapping("/dashboard/stats") public DashboardStats stats(){return service.dashboard();}
    @GetMapping("/analytics/activity") public List<ActivityData> activity(){return service.activity();}
    @GetMapping("/analytics/health") public List<HealthMetric> health(){return service.health();}
    @GetMapping("/residents") public List<ResidentDto> residents(@RequestParam(required=false) String search,@RequestParam(required=false) String status){return service.residents(search,status);}
    @GetMapping("/residents/{id}") public ResidentDto resident(@PathVariable String id){return service.residents(id,null).stream().filter(x->x.id().equals(id)).findFirst().orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Resident not found"));}
    @GetMapping("/monitoring/feed") public List<MonitoringFeed> feed(){return service.feed();}
}
