package com.paw360.record;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.paw360.auth.AppUser;
import com.paw360.auth.LoggedInUser;
import com.paw360.auth.UserRepository;
import com.paw360.pet.Gender;
import com.paw360.pet.PetRequest;
import com.paw360.pet.PetService;
import com.paw360.pet.Species;
import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Uses your local database. @Transactional removes the test data after each test. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MedicalRecordTest {

    private static final byte[] PDF = "%PDF-1.7 test".getBytes(StandardCharsets.US_ASCII);

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PetService pets;
    @Autowired
    private MedicalRecordFileRepository files;
    @Autowired
    private EntityManager entityManager;

    @Test
    void uploadThenOpenThenDelete() throws Exception {
        LoggedInUser priya = newUser("priya@test.example");
        String records = recordsUrl(priya);
        long filesBefore = files.count();

        String saved = upload(priya, records, "..\\folder/report.pdf", PDF)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("report.pdf"))
                .andReturn().getResponse().getContentAsString();
        String record = records + "/" + JsonPath.read(saved, "$.id");

        mvc.perform(get(record + "/file").with(user(priya)))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(content().bytes(PDF));
        mvc.perform(delete(record).with(user(priya)).with(csrf())).andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(filesBefore, files.count());
    }

    @Test
    void renamedFilesAreRejected() throws Exception {
        LoggedInUser priya = newUser("priya@test.example");
        byte[] notAPdf = "<script>alert(1)</script>".getBytes(StandardCharsets.US_ASCII);
        upload(priya, recordsUrl(priya), "report.pdf", notAPdf).andExpect(status().isUnsupportedMediaType());
        upload(priya, recordsUrl(priya), "empty.pdf", new byte[0]).andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void otherUsersCannotOpenFiles() throws Exception {
        LoggedInUser priya = newUser("priya@test.example");
        LoggedInUser rahul = newUser("rahul@test.example");
        String records = recordsUrl(priya);
        String saved = upload(priya, records, "report.pdf", PDF).andReturn().getResponse().getContentAsString();
        String record = records + "/" + JsonPath.read(saved, "$.id");

        mvc.perform(get(record + "/file")).andExpect(status().isUnauthorized());
        mvc.perform(get(record + "/file").with(user(rahul))).andExpect(status().isNotFound());
        mvc.perform(get(records).with(user(rahul))).andExpect(status().isNotFound());
        mvc.perform(delete(record).with(user(rahul)).with(csrf())).andExpect(status().isNotFound());
        upload(rahul, records, "report.pdf", PDF).andExpect(status().isNotFound());
    }

    private ResultActions upload(LoggedInUser user, String url, String name, byte[] content) throws Exception {
        return mvc.perform(multipart(url)
                .file(new MockMultipartFile("file", name, "application/pdf", content))
                .param("title", "Blood test").param("type", "TEST_REPORT").param("recordDate", "2026-01-15")
                .with(user(user)).with(csrf()));
    }

    private LoggedInUser newUser(String email) {
        return new LoggedInUser(users.saveAndFlush(new AppUser("Test", email, "not-a-real-hash")));
    }

    private String recordsUrl(LoggedInUser owner) {
        PetRequest bruno = new PetRequest("Bruno", Species.DOG, null, Gender.MALE, null, null, null);
        return "/api/pets/" + pets.create(owner.getId(), bruno).id() + "/records";
    }
}
