package com.omnicare.api;

import com.omnicare.api.ApiModels.*;
import com.omnicare.persistence.OmniCareService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class ManagementController {
    private final OmniCareService service; public ManagementController(OmniCareService service){this.service=service;}
    @GetMapping("/families") public PageResponse<FamilySummary> families(@RequestParam(required=false) String search,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int pageSize){return service.familyPage(search,page,pageSize);}
    @GetMapping("/families/{id}") public FamilyDetail family(@PathVariable String id){return service.family(id);}
    @PostMapping("/families") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<FamilyDetail> createFamily(@Valid @RequestBody FamilyUpsertRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.saveFamily(null,r));}
    @PutMapping("/families/{id}") @PreAuthorize("hasRole('ADMIN')") public FamilyDetail updateFamily(@PathVariable String id,@Valid @RequestBody FamilyUpsertRequest r){return service.saveFamily(id,r);}
    @DeleteMapping("/families/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> deleteFamily(@PathVariable String id){service.deleteFamily(id);return ResponseEntity.noContent().build();}

    @GetMapping("/elders") public PageResponse<ElderDetail> elders(@RequestParam(required=false) String search,@RequestParam(required=false) String status,@RequestParam(required=false) String riskLevel,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int pageSize){return service.elderPage(search,status,riskLevel,page,pageSize);}
    @GetMapping("/elders/{id}") public ElderDetail elder(@PathVariable String id){return service.elder(id);}
    @PostMapping("/elders") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<ElderDetail> createElder(@Valid @RequestBody ElderUpsertRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.saveElder(null,r));}
    @PutMapping("/elders/{id}") @PreAuthorize("hasRole('ADMIN')") public ElderDetail updateElder(@PathVariable String id,@Valid @RequestBody ElderUpsertRequest r){return service.saveElder(id,r);}
    @DeleteMapping("/elders/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> deleteElder(@PathVariable String id){service.deleteElder(id);return ResponseEntity.noContent().build();}

    @GetMapping("/devices") public PageResponse<DeviceDto> devices(@RequestParam(required=false) String search,@RequestParam(required=false) String status,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int pageSize){return service.devicePage(search,status,page,pageSize);}
    @GetMapping("/devices/{id}") public DeviceDto device(@PathVariable String id){return service.device(id);}
    @PostMapping("/devices") @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN')") public ResponseEntity<DeviceDto> createDevice(@Valid @RequestBody DeviceUpsertRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.saveDevice(null,r));}
    @PutMapping("/devices/{id}") @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN')") public DeviceDto updateDevice(@PathVariable String id,@Valid @RequestBody DeviceUpsertRequest r){return service.saveDevice(id,r);}
    @DeleteMapping("/devices/{id}") @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN')") public ResponseEntity<Void> deleteDevice(@PathVariable String id){service.deleteDevice(id);return ResponseEntity.noContent().build();}
    @PostMapping("/devices/connectivity-check") @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN')") public PageResponse<DeviceDto> checkDevices(@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="50") int pageSize){return service.devicePage(null,null,page,pageSize);}
}
