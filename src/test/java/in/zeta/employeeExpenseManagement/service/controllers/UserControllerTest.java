package in.zeta.employeeExpenseManagement.service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.controller.UserController;
import in.zeta.employeeExpenseManagement.dto.UserDTO;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetCurrentUser() throws Exception {
        UserDTO mockUser = UserDTO.builder()
                .id(UUID.randomUUID())
                .email("testuser@example.com")
                .firstName("Test")
                .lastName("User")
                .role(Role.EMPLOYEE)
                .build();
        Mockito.when(userService.getCurrentUser()).thenReturn(mockUser);
        mockMvc.perform(get("/users/current"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockUser)));
        Mockito.verify(userService).getCurrentUser();
    }

    @Test
    void testGetCurrentUser_Failure() throws Exception {
        Mockito.when(userService.getCurrentUser()).thenReturn(null);
        mockMvc.perform(get("/users/current"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
        Mockito.verify(userService).getCurrentUser();
    }

}
