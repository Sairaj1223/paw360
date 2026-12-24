package com.paw360.assistant;

import com.paw360.auth.LoggedInUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pets/{petId}/assistant")
public class AssistantController {

    private final AssistantService service;

    public AssistantController(AssistantService service) {
        this.service = service;
    }

    @GetMapping
    public ChatResponse getChat(@AuthenticationPrincipal LoggedInUser user, @PathVariable("petId") Long petId) {
        return service.getChat(user.getId(), petId);
    }

    @PostMapping
    public ChatResponse ask(@AuthenticationPrincipal LoggedInUser user, @PathVariable("petId") Long petId,
            @Valid @RequestBody AskRequest request) {
        return service.ask(user.getId(), petId, request.question(), request.photo());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearChat(@AuthenticationPrincipal LoggedInUser user, @PathVariable("petId") Long petId) {
        service.clearChat(user.getId(), petId);
    }
}
