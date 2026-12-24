package com.paw360.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Uses your local database. @Transactional removes the test data after each test. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginAndPetsTest {

    private static final String BRUNO = "{\"name\":\"Bruno\",\"species\":\"DOG\",\"gender\":\"MALE\"}";

    @Autowired
    private MockMvc mvc;

    @Test
    void petsNeedLogin() throws Exception {
        mvc.perform(get("/api/pets")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("rahul@test.example");
        mvc.perform(post("/api/auth/login").with(csrf())
                        .param("email", "rahul@test.example").param("password", "wrong-password"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestsWithoutCsrfTokenAreRejected() throws Exception {
        mvc.perform(post("/api/pets").session(newUser("rahul@test.example"))
                        .contentType(MediaType.APPLICATION_JSON).content(BRUNO))
                .andExpect(status().isForbidden());
    }

    @Test
    void usersCannotReachEachOthersPets() throws Exception {
        MockHttpSession priya = newUser("priya@test.example");
        MockHttpSession rahul = newUser("rahul@test.example");

        String saved = mvc.perform(post("/api/pets").session(priya).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BRUNO))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String petUrl = "/api/pets/" + JsonPath.read(saved, "$.id");

        mvc.perform(get("/api/pets").session(priya)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/pets").session(rahul)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get(petUrl).session(rahul)).andExpect(status().isNotFound());
        mvc.perform(put(petUrl).session(rahul).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BRUNO))
                .andExpect(status().isNotFound());
        mvc.perform(delete(petUrl).session(rahul).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(get(petUrl).session(priya)).andExpect(status().isOk());
    }

    private void register(String email) throws Exception {
        String body = "{\"name\":\"Test\",\"email\":\"" + email + "\",\"password\":\"test-password\"}";
        mvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private MockHttpSession newUser(String email) throws Exception {
        register(email);
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                        .param("email", email).param("password", "test-password"))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }
}
