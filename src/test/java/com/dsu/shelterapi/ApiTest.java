package com.dsu.shelterapi;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiTest {

    @Autowired
    private MockMvc mvc;

    private String bearer(String username) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "%s", "password": "%s1234" }
                                """.formatted(username, username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.accessToken");
        return "Bearer " + token;
    }

    private static String visit(int daysFromToday, String message) {
        return """
                { "visitDate": "%s", "message": "%s" }
                """.formatted(LocalDate.now().plusDays(daysFromToday), message);
    }

    @Test
    void secondRequestForSameDogIs409() throws Exception {
        mvc.perform(post("/api/dogs/1/requests")
                        .header("Authorization", bearer("anna"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visit(3, "Max again, please let me visit.")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("you already have an adoption request for dog 1"));
    }

    @Test
    void visitDateTooFarAheadIs400() throws Exception {
        mvc.perform(post("/api/dogs/4/requests")
                        .header("Authorization", bearer("anna"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visit(20, "Luna looks lovely, can I visit?")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("visitDate must be 1 to 14 days after today"));
    }

    @Test
    void editingAnotherUsersRequestIs403() throws Exception {
        mvc.perform(put("/api/requests/1")
                        .header("Authorization", bearer("ben"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visit(4, "This is not my request.")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("adoption request 1 belongs to another user"));
    }

    @Test
    void userCreatingDogIs403() throws Exception {
        mvc.perform(post("/api/dogs")
                        .header("Authorization", bearer("anna"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Daisy", "breed": "Poodle",
                                  "ageYears": 2, "arrivedOn": "2026-11-30" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("admin role required"));
    }

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/api/requests/mine"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("login required"));
    }

    @Test
    void deleteDogWithRequestsIs409() throws Exception {
        mvc.perform(delete("/api/dogs/1")
                        .header("Authorization", bearer("admin")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("dog 1 has adoption requests"));
    }

    @Test
    void missingVisitDateIs400() throws Exception {
        mvc.perform(post("/api/dogs/4/requests")
                        .header("Authorization", bearer("anna"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "message": "Luna looks lovely, can I visit?" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("request has invalid fields"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("visitDate"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("visitDate is required"));
    }

    @Test
    void createRequestIs201WithLocation() throws Exception {
        mvc.perform(post("/api/dogs/4/requests")
                        .header("Authorization", bearer("anna"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visit(3, "Luna looks lovely, can I visit?")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.owner").value("anna"))
                .andExpect(jsonPath("$.dogName").value("Luna"));
    }

    @Test
    void mineListsOnlyMyRequests() throws Exception {
        mvc.perform(get("/api/requests/mine")
                        .header("Authorization", bearer("ben")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[*].owner").value(everyItem(is("ben"))));
    }

    @Test
    void filterDogsByMaxAge() throws Exception {
        mvc.perform(get("/api/dogs").param("maxAge", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Max"));
    }

    @Test
    void adminDeletesDogWithoutRequestsIs204() throws Exception {
        mvc.perform(delete("/api/dogs/4")
                        .header("Authorization", bearer("admin")))
                .andExpect(status().isNoContent());
    }
}
