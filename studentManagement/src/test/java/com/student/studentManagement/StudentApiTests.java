package com.student.studentManagement;

import com.student.studentManagement.config.DemoData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.student.studentManagement.repository.StudentRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiTests {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private StudentRepository repository;
    @Autowired
    private DemoData demoData;

    @BeforeEach
    void startWithSampleStudents() {
        demoData.resetStudents();
    }

    private String json(String name, String admissionNo, String email, int year) {
        return """
                {"name":"%s","admissionNo":"%s","email":"%s","department":"CSE","year":%d}
                """.formatted(name, admissionNo, email, year);
    }

    private Long idOf(String admissionNo) {
        return repository.findByAdmissionNo(admissionNo).orElseThrow().getId();
    }

    @Test
    void searchCombinesKeywordDepartmentAndYear() throws Exception {
        mvc.perform(get("/api/students/search"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(28));
        mvc.perform(get("/api/students/search").param("department", "CSE").param("year", "4"))
                .andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get("/api/students/search").param("keyword", "MEERA").param("department", ""))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Meera Nair"));
    }

    @Test
    void updateChangesTheStudent() throws Exception {
        mvc.perform(put("/api/students/id/" + idOf("GU1001")).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Aarav M", "GU1001", "aarav@example.com", 3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aarav M"))
                .andExpect(jsonPath("$.year").value(3));
    }

    @Test
    void updateRejectsAnotherStudentsAdmissionNumber() throws Exception {
        mvc.perform(put("/api/students/id/" + idOf("GU1001")).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Aarav M", "GU1002", "aarav@example.com", 3)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.admissionNo").exists());
    }

    @Test
    void addChecksTheDetails() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "GU2001", "not-an-email", 9)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.year").exists());
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json("New Student", "GU2001", "new@example.com", 1)))
                .andExpect(status().isCreated());
    }

    @Test
    void missingStudentGivesNotFound() throws Exception {
        mvc.perform(get("/api/students/admission/NOPE")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/students/id/999999")).andExpect(status().isNotFound());
    }

    @Test
    void deleteRemovesTheStudent() throws Exception {
        mvc.perform(delete("/api/students/id/" + idOf("GU1005"))).andExpect(status().isOk());
        mvc.perform(get("/api/students/admission/GU1005")).andExpect(status().isNotFound());
    }
}
