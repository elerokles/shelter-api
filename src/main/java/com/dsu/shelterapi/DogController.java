package com.dsu.shelterapi;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dogs")
public class DogController {

    private final DogService dogService;

    public DogController(DogService dogService) {
        this.dogService = dogService;
    }

    @GetMapping
    public List<DogResponse> list(@RequestParam(required = false) Integer maxAge) {
        return dogService.search(maxAge).stream()
                .map(DogResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public DogResponse findOne(@PathVariable Long id) {
        return DogResponse.from(dogService.get(id));
    }

    @PostMapping
    public ResponseEntity<DogResponse> create(@Valid @RequestBody DogCreateRequest request) {
        Dog dog = dogService.create(request);
        return ResponseEntity
                .created(URI.create("/api/dogs/" + dog.getId()))
                .body(DogResponse.from(dog));
    }

    @PutMapping("/{id}")
    public DogResponse replace(@PathVariable Long id,
                               @Valid @RequestBody DogCreateRequest request) {
        return DogResponse.from(dogService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dogService.delete(id);
    }
}
