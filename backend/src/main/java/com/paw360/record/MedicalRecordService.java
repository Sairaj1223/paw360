package com.paw360.record;

import com.paw360.common.FileTypeChecker;
import com.paw360.common.NotFoundException;
import com.paw360.pet.PetService;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** The logic for medical records. Every method first checks that the pet belongs to the user. */
@Service
@Transactional(readOnly = true)
public class MedicalRecordService {

    private static final int MAX_FILE_NAME = 200;

    private final MedicalRecordRepository records;
    private final MedicalRecordFileRepository files;
    private final PetService pets;

    public MedicalRecordService(MedicalRecordRepository records, MedicalRecordFileRepository files,
            PetService pets) {
        this.records = records;
        this.files = files;
        this.pets = pets;
    }

    /** What the browser needs to show a file. */
    public record Download(String fileName, String contentType, byte[] content) {
    }

    public List<MedicalRecordResponse> findForPet(Long ownerId, Long petId) {
        pets.checkOwner(ownerId, petId);
        return records.findAllByPetIdOrderByRecordDateDescIdDesc(petId).stream()
                .map(MedicalRecordResponse::from).toList();
    }

    public Download download(Long ownerId, Long petId, Long id) {
        MedicalRecord record = getRecord(ownerId, petId, id);
        MedicalRecordFile file = files.findById(id)
                .orElseThrow(() -> new NotFoundException("File not found"));
        return new Download(record.getFileName(), record.getContentType(), file.getContent());
    }

    /** Saves the details and the file. @Transactional saves both or neither. */
    @Transactional
    public MedicalRecordResponse create(Long ownerId, Long petId, MedicalRecordRequest request) {
        pets.checkOwner(ownerId, petId);
        byte[] content = read(request.file());
        String contentType = FileTypeChecker.findType(content)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF, JPG and PNG files are allowed"));

        MedicalRecord record = records.save(new MedicalRecord(petId, request.title().trim(), request.type(),
                request.recordDate(), cleanFileName(request.file()), contentType, content.length));
        files.save(new MedicalRecordFile(record.getId(), content));
        return MedicalRecordResponse.from(record);
    }

    /** The database deletes the file together with its record. */
    @Transactional
    public void delete(Long ownerId, Long petId, Long id) {
        records.delete(getRecord(ownerId, petId, id));
    }

    private MedicalRecord getRecord(Long ownerId, Long petId, Long id) {
        pets.checkOwner(ownerId, petId);
        return records.findByIdAndPetId(id, petId)
                .orElseThrow(() -> new NotFoundException("Medical record not found"));
    }

    private static byte[] read(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Keeps only the name, without folders or hidden characters. */
    private static String cleanFileName(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1)
                .replaceAll("\\p{Cntrl}", "").trim();
        if (name.isEmpty()) return "document";
        // Cut from the start, so the ending (.pdf) stays.
        return name.length() <= MAX_FILE_NAME ? name : name.substring(name.length() - MAX_FILE_NAME);
    }
}
