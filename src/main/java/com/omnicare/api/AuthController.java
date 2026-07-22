package com.omnicare.api;

import com.omnicare.api.ApiModels.*;
import com.omnicare.persistence.OmniCareService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final OmniCareService service; public AuthController(OmniCareService service){this.service=service;}
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request){return service.login(request);}
    @GetMapping("/me") public UserDto me(Authentication auth){return service.me(auth.getName());}
    @PostMapping("/logout") public ResponseEntity<Void> logout(){return ResponseEntity.noContent().build();}
}
