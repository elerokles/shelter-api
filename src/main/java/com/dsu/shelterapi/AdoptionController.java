package com.dsu.shelterapi;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    @GetMapping("/dogs/{dogId}/requests")
    public List<AdoptionResponse> listForDog(@PathVariable Long dogId) {
        return adoptionService.findByDog(dogId).stream()
                .map(AdoptionResponse::from)
                .toList();
    }

    @PostMapping("/dogs/{dogId}/requests")
    public ResponseEntity<AdoptionResponse> create(
            @PathVariable Long dogId,
            @Valid @RequestBody AdoptionCreateRequest request,
            Authentication authentication) {
        AdoptionRequest r = adoptionService.create(dogId, authentication.getName(),
                request.visitDate(), request.message());
        return ResponseEntity
                .created(URI.create("/api/requests/" + r.getId()))
                .body(AdoptionResponse.from(r));
    }

    @GetMapping("/requests/mine")
    public List<AdoptionResponse> mine(Authentication authentication) {
        return adoptionService.findMine(authentication.getName()).stream()
                .map(AdoptionResponse::from)
                .toList();
    }

    @GetMapping("/requests/{id}")
    public AdoptionResponse findOne(@PathVariable Long id, Authentication authentication) {
        return AdoptionResponse.from(
                adoptionService.get(id, authentication.getName(), isAdmin(authentication)));
    }

    @PutMapping("/requests/{id}")
    public AdoptionResponse update(@PathVariable Long id,
                                   @Valid @RequestBody AdoptionCreateRequest request,
                                   Authentication authentication) {
        return AdoptionResponse.from(adoptionService.update(id, authentication.getName(),
                request.visitDate(), request.message()));
    }

    @DeleteMapping("/requests/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        adoptionService.delete(id, authentication.getName(), isAdmin(authentication));
    }

    private static boolean isAdmin(Authentication a) {
        return a.getAuthorities().stream()
                .anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
    }
}
