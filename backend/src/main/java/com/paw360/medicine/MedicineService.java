package com.paw360.medicine;

import com.paw360.common.NotFoundException;
import com.paw360.pet.PetService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** The logic for medicines. Every method first checks that the pet belongs to the user. */
@Service
@Transactional(readOnly = true)
public class MedicineService {

    private final MedicineRepository medicines;
    private final PetService pets;

    public MedicineService(MedicineRepository medicines, PetService pets) {
        this.medicines = medicines;
        this.pets = pets;
    }

    /** Active medicines come first, then upcoming, then finished. */
    public List<MedicineResponse> findForPet(Long ownerId, Long petId) {
        pets.checkOwner(ownerId, petId);
        return medicines.findAllByPetIdOrderByStartDateDescIdDesc(petId).stream()
                .map(MedicineResponse::from)
                .sorted(Comparator.comparing(MedicineResponse::status))
                .toList();
    }

    public List<MedicineResponse> findToday(Long ownerId) {
        return medicines.findActive(ownerId, LocalDate.now()).stream().map(MedicineResponse::from).toList();
    }

    @Transactional
    public MedicineResponse create(Long ownerId, Long petId, MedicineRequest request) {
        pets.checkOwner(ownerId, petId);
        Medicine medicine = new Medicine(petId);
        copy(request, medicine);
        return MedicineResponse.from(medicines.save(medicine));
    }

    @Transactional
    public MedicineResponse update(Long ownerId, Long petId, Long id, MedicineRequest request) {
        Medicine medicine = getMedicine(ownerId, petId, id);
        copy(request, medicine);
        return MedicineResponse.from(medicine);
    }

    @Transactional
    public void delete(Long ownerId, Long petId, Long id) {
        medicines.delete(getMedicine(ownerId, petId, id));
    }

    private Medicine getMedicine(Long ownerId, Long petId, Long id) {
        pets.checkOwner(ownerId, petId);
        return medicines.findByIdAndPetId(id, petId)
                .orElseThrow(() -> new NotFoundException("Medicine not found"));
    }

    private void copy(MedicineRequest request, Medicine medicine) {
        if (request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The end date is before the start date");
        }
        medicine.setMedicineName(request.medicineName().trim());
        medicine.setDose(request.dose().trim());
        medicine.setTimesPerDay(request.timesPerDay());
        medicine.setStartDate(request.startDate());
        medicine.setEndDate(request.endDate());
        medicine.setInstructions(request.instructions());
    }
}
