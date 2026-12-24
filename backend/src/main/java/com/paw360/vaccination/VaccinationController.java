package com.paw360.vaccination;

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

@RestController
@RequestMapping("/api")
public class VaccinationController {

    private static final String FOR_PET = "/pets/{petId}/vaccinations";

    private final VaccinationService service;

    public VaccinationController(VaccinationService service) {
        this.service = service;
    }

    /** Overdue and due-soon vaccines for all of the user's pets. */
    @GetMapping("/vaccinations/due")
    public List<VaccinationResponse> findDue(@AuthenticationPrincipal LoggedInUser user) {
        return service.findDue(user.getId());
    }

    @GetMapping(FOR_PET)
    public List<VaccinationResponse> findForPet(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId) {
        return service.findForPet(user.getId(), petId);
    }

    @PostMapping(FOR_PET)
    @ResponseStatus(HttpStatus.CREATED)
    public VaccinationResponse create(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @Valid @RequestBody VaccinationRequest request) {
        return service.create(user.getId(), petId, request);
    }

    @PutMapping(FOR_PET + "/{id}")
    public VaccinationResponse update(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id,
            @Valid @RequestBody VaccinationRequest request) {
        return service.update(user.getId(), petId, id, request);
    }

    @PostMapping(FOR_PET + "/{id}/given")
    public VaccinationResponse markGiven(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id,
            @Valid @RequestBody DoseGivenRequest request) {
        return service.markGiven(user.getId(), petId, id, request);
    }

    @DeleteMapping(FOR_PET + "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id) {
        service.delete(user.getId(), petId, id);
    }
}
