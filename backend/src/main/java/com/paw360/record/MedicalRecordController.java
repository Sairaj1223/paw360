package com.paw360.record;

import com.paw360.auth.LoggedInUser;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pets/{petId}/records")
public class MedicalRecordController {

    private final MedicalRecordService service;

    public MedicalRecordController(MedicalRecordService service) {
        this.service = service;
    }

    @GetMapping
    public List<MedicalRecordResponse> findForPet(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId) {
        return service.findForPet(user.getId(), petId);
    }

    /** Files need @ModelAttribute (a form), because JSON cannot carry a file. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecordResponse create(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @Valid @ModelAttribute MedicalRecordRequest request) {
        return service.create(user.getId(), petId, request);
    }

    /** "inline" opens the file in the browser instead of downloading it. */
    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> download(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id) {
        MedicalRecordService.Download file = service.download(user.getId(), petId, id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal LoggedInUser user,
            @PathVariable("petId") Long petId, @PathVariable("id") Long id) {
        service.delete(user.getId(), petId, id);
    }
}
