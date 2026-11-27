package com.railways.train_scheduler;

import com.railways.train_scheduler.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
public class EmergencyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    public void testHaltAllTraffic_WithAdminRole_ShouldReturnOk() throws Exception {
        org.springframework.security.core.userdetails.UserDetails adminDetails = 
            new org.springframework.security.core.userdetails.User(
                "admin", "password", Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        
        Mockito.when(userDetailsService.loadUserByUsername(eq("admin"))).thenReturn(adminDetails);

        String token = jwtUtil.generateToken(adminDetails);

        mockMvc.perform(post("/emergency/halt-all")
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .content("{\"description\": \"Test Halt\"}"))
                .andExpect(status().isOk());
    }

    @Test
    public void testHaltAllTraffic_WithUserRole_ShouldReturnForbidden() throws Exception {
        org.springframework.security.core.userdetails.UserDetails userDetails = 
            new org.springframework.security.core.userdetails.User(
                "user", "password", Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
        
        Mockito.when(userDetailsService.loadUserByUsername(eq("user"))).thenReturn(userDetails);

        String token = jwtUtil.generateToken(userDetails);

        mockMvc.perform(post("/emergency/halt-all")
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .content("{\"description\": \"Test Halt\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testHaltAllTraffic_WithoutToken_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/emergency/halt-all")
                .contentType("application/json")
                .content("{\"description\": \"Test Halt\"}"))
                .andExpect(status().isForbidden());
    }
}
