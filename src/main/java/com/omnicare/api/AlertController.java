package com.omnicare.api;

import com.omnicare.api.ApiModels.*;
import com.omnicare.persistence.OmniCareService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import java.nio.charset.StandardCharsets;

@RestController @RequestMapping("/api/alerts")
public class AlertController {
    private final OmniCareService service; public AlertController(OmniCareService service){this.service=service;}
    @GetMapping public PageResponse<AlertDto> list(@RequestParam(required=false) String search,@RequestParam(required=false) String type,@RequestParam(required=false) String riskLevel,@RequestParam(required=false) String severity,@RequestParam(required=false) String status,@RequestParam(defaultValue="createdAt") String sortBy,@RequestParam(defaultValue="desc") String sortDir,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="8") int pageSize){return service.alertPage(search,type,riskLevel,severity,status,sortBy,sortDir,page,pageSize);}
    @GetMapping("/stats") public AlertStats stats(){return service.alertStats();}
    @GetMapping("/{id}") public AlertDto detail(@PathVariable String id){return service.alert(id);}
    @PostMapping("/{id}/acknowledge") @PreAuthorize("hasAnyRole('ADMIN','CAREGIVER')") public AlertDto acknowledge(@PathVariable String id,Authentication auth){return service.acknowledge(id,actor(auth));}
    @PostMapping("/{id}/resolve") @PreAuthorize("hasAnyRole('ADMIN','CAREGIVER')") public AlertDto resolve(@PathVariable String id,Authentication auth){return service.resolve(id,actor(auth));}
    @GetMapping(value="/export",produces="text/csv") public ResponseEntity<byte[]> export(){String csv="id,type,severity,riskLevel,status,title,createdAt\n"+service.alertPage(null,null,null,null,null,"createdAt","desc",1,50).data().stream().map(a->String.join(",",a.id(),a.type(),a.severity(),a.riskLevel(),a.status(),quote(a.title()),a.createdAt().toString())).collect(java.util.stream.Collectors.joining("\n"));return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv")).header("Content-Disposition","attachment; filename=alerts.csv").body(csv.getBytes(StandardCharsets.UTF_8));}
    private String actor(Authentication a){return service.me(a.getName()).name();}
    private String quote(String value){return "\""+value.replace("\"","\"\"")+"\"";}
}
