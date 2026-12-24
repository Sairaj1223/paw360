package com.paw360.pet;

import com.paw360.auth.LoggedInUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Receives web requests for pets and passes them to PetService. */
@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetService service;

    public PetController(PetService service) {
        this.service = service;
    }

    @GetMapping
    public List<PetResponse> findAll(@AuthenticationPrincipal LoggedInUser user) {
        return service.findAll(user.getId());
    }

    @GetMapping("/{id}")
    public PetResponse findOne(@AuthenticationPrincipal LoggedInUser user, @PathVariable("id") Long id) {
        return service.findOne(user.getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetResponse create(@AuthenticationPrincipal LoggedInUser user,
            @Valid @RequestBody PetRequest request) {
        return service.create(user.getId(), request);
    }

    @PutMapping("/{id}")
    public PetResponse update(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("id") Long id, @Valid @RequestBody PetRequest request) {
        return service.update(user.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal LoggedInUser user, @PathVariable("id") Long id) {
        service.delete(user.getId(), id);
    }
}
