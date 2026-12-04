package com.assginment.swe645.studentSurveyMicroservice;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.assginment.swe645.studentSurveyMicroservice.Repo.StudentRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SurveyApiTests {

    private static final String BASE = "/api/survey/test";

    private static final String VALID = """
            {"firstName":"Ada","lastName":"Lovelace","streetAddress":"1 Main St","city":"Fairfax",
             "state":"VA","zip":"22030","phoneNumber":"5551234567","email":"ada@example.com",
             "dateOfSurvey":"2024-11-01","likedMost":["CAMPUS","SPORTS"],
             "interestSource":"FRIENDS","recommendLikelihood":"VERY_LIKELY"}
            """;

    @Autowired MockMvc mvc;
    @Autowired StudentRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private long create() throws Exception {
        String body = mvc.perform(post(BASE + "/create").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) com.jayway.jsonpath.JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void createsReadsUpdatesAndDeletesASurvey() throws Exception {
        long id = create();
        mvc.perform(get(BASE + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likedMost", hasItem("SPORTS")));
        mvc.perform(get(BASE + "/all")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));

        mvc.perform(put(BASE + "/update/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(VALID.replace("Fairfax", "Arlington")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Arlington"));

        mvc.perform(delete(BASE + "/delete/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(BASE + "/" + id)).andExpect(status().isNotFound());
        mvc.perform(get(BASE + "/all")).andExpect(status().isNoContent());
    }

    @Test
    void rejectsInvalidSurveysWithFieldErrors() throws Exception {
        mvc.perform(post(BASE + "/create").contentType(MediaType.APPLICATION_JSON)
                .content(VALID.replace("\"Ada\"", "\"\"").replace("ada@example.com", "not-an-email")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$", hasItem("firstName: First name is required")));
    }

    @Test
    void unknownIdsReturn404() throws Exception {
        mvc.perform(put(BASE + "/update/999").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound());
        mvc.perform(delete(BASE + "/delete/999")).andExpect(status().isNotFound());
    }

    @Test
    void allowsOnlyTheConfiguredBrowserOrigin() throws Exception {
        mvc.perform(options(BASE + "/all").header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(options(BASE + "/all").header("Origin", "https://evil.example")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
