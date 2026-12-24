package com.paw360.medicine;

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
public class MedicineController {

    private static final String FOR_PET = "/pets/{petId}/medicines";

    private final MedicineService service;

    public MedicineController(MedicineService service) {
        this.service = service;
    }

    /** Medicines to give today, for all of the user's pets. */
    @GetMapping("/medicines/today")
    public List<MedicineResponse> findToday(@AuthenticationPrincipal LoggedInUser user) {
        return service.findToday(user.getId());
    }

    @GetMapping(FOR_PET)
    public List<MedicineResponse> findForPet(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId) {
        return service.findForPet(user.getId(), petId);
    }

    @PostMapping(FOR_PET)
    @ResponseStatus(HttpStatus.CREATED)
    public MedicineResponse create(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @Valid @RequestBody MedicineRequest request) {
        return service.create(user.getId(), petId, request);
    }

    @PutMapping(FOR_PET + "/{id}")
    public MedicineResponse update(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id,
            @Valid @RequestBody MedicineRequest request) {
        return service.update(user.getId(), petId, id, request);
    }

    @DeleteMapping(FOR_PET + "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id) {
        service.delete(user.getId(), petId, id);
    }
}
