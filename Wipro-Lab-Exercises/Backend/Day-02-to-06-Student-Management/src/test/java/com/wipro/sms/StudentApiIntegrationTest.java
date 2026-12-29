package com.wipro.sms;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiIntegrationTest {
    @Autowired MockMvc mvc;

    @Test
    void createAndList() throws Exception {
        String json = """
            {"studentName":"Ravi","department":"ECE","email":"ravi@example.com","marks":78}
            """;
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(json))
           .andExpect(status().isCreated()).andExpect(jsonPath("$.studentName").value("Ravi"));
        mvc.perform(get("/students")).andExpect(status().isOk());
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(json))
           .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
               .content("{\"studentName\":\"\",\"email\":\"bad\",\"marks\":150}"))
           .andExpect(status().isBadRequest());
    }

    @Test
    void missingStudentGives404() throws Exception {
        mvc.perform(get("/students/9999")).andExpect(status().isNotFound());
    }
}
