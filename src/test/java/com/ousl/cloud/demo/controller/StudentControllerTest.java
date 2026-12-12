package com.ousl.cloud.demo.controller;

import com.ousl.cloud.demo.entity.Student;
import com.ousl.cloud.demo.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    private static final String STUDENT_JSON =
            "{\"name\":\"Kamal Perera\",\"email\":\"kamal@ousl.lk\",\"course\":\"Cloud Computing\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentRepository studentRepository;

    private static Student kamal() {
        Student s = new Student("Kamal Perera", "kamal@ousl.lk", "Cloud Computing");
        s.setId(1L);
        return s;
    }

    @Test
    void createStudent_returns201() throws Exception {
        when(studentRepository.findByEmailIgnoreCase("kamal@ousl.lk")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenReturn(kamal());

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/students/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Kamal Perera"))
                .andExpect(jsonPath("$.email").value("kamal@ousl.lk"));
    }

    @Test
    void createStudent_invalidInput_returns400() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad-email\",\"course\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.course").exists());
    }

    @Test
    void createStudent_duplicateEmail_returns409() throws Exception {
        when(studentRepository.findByEmailIgnoreCase("kamal@ousl.lk")).thenReturn(Optional.of(kamal()));

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getAllStudents_returns200() throws Exception {
        when(studentRepository.findAll()).thenReturn(List.of(kamal()));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].course").value("Cloud Computing"));
    }

    @Test
    void getStudentById_foundAndNotFound() throws Exception {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(kamal()));
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kamal Perera"));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateStudent_returns200() throws Exception {
        Student updated = kamal();
        updated.setCourse("DevSecOps");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(kamal()));
        when(studentRepository.findByEmailIgnoreCase("kamal@ousl.lk")).thenReturn(Optional.of(kamal()));
        when(studentRepository.save(any(Student.class))).thenReturn(updated);

        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kamal Perera\",\"email\":\"kamal@ousl.lk\",\"course\":\"DevSecOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("DevSecOps"));
    }

    @Test
    void deleteStudent_returns204And404() throws Exception {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
        verify(studentRepository).deleteById(1L);

        mockMvc.perform(delete("/api/students/99"))
                .andExpect(status().isNotFound());
    }
}
