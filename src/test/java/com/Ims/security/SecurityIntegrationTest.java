
package com.Ims.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.Ims.security.entity.Role;
import com.Ims.security.entity.User;
import com.Ims.security.repository.UserRepository;
import com.Ims.security.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String studentToken;
    private String adminToken;

    @BeforeEach
    void setUp() {

        String uniqueId = UUID.randomUUID().toString();

        // Create STUDENT user
        User student = new User();
        student.setName("Security Test Student");
        student.setEmail("student-" + uniqueId + "@example.com");
        student.setPassword("TestPassword@123");
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        student.setAccountLocked(false);
        student.setFailedLoginAttempts(0);

        student = userRepository.saveAndFlush(student);

        // Create ADMIN user
        User admin = new User();
        admin.setName("Security Test Admin");
        admin.setEmail("admin-" + uniqueId + "@example.com");
        admin.setPassword("TestPassword@123");
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        admin.setAccountLocked(false);
        admin.setFailedLoginAttempts(0);

        admin = userRepository.saveAndFlush(admin);

        // Generate actual JWT access tokens
        studentToken = jwtService.generateAccessToken(student.getEmail());
        adminToken = jwtService.generateAccessToken(admin.getEmail());
    }

    @Test
    void adminEndpointWithoutTokenShouldReturn401() throws Exception {

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpointWithStudentTokenShouldReturn403() throws Exception {

        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminEndpointWithAdminTokenShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void studentCanAccessCourses() throws Exception {

        mockMvc.perform(get("/api/courses")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());
    }

    @Test
    void studentCannotCreateCourse() throws Exception {

        mockMvc.perform(post("/api/courses")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
    }
}
