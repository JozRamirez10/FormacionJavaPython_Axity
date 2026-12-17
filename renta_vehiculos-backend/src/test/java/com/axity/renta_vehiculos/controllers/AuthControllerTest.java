package com.axity.renta_vehiculos.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.axity.renta_vehiculos.dtos.requests.LoginRequest;
import com.axity.renta_vehiculos.dtos.responses.LoginResponse;
import com.axity.renta_vehiculos.exceptions.GlobalExceptionHandler;
import com.axity.renta_vehiculos.services.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

	private MockMvc mockMvc;

	@Mock
	private AuthService authService;

	@InjectMocks
	private AuthController authController;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(authController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();
	}

	@Test
	void login_conCredencialesValidasDebeRetornar200YToken() throws Exception {
		LoginResponse response = new LoginResponse("jwt-token-demo", "EMP-001", "Carlos Mendoza", "EMPLOYEE");
		when(authService.login(any(LoginRequest.class))).thenReturn(response);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "employeeNumber": "EMP-001",
								  "password": "Empleado123!"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("jwt-token-demo"))
				.andExpect(jsonPath("$.role").value("EMPLOYEE"));
	}

	@Test
	void login_conCredencialesIncorrectasDebeRetornar401() throws Exception {
		when(authService.login(any(LoginRequest.class)))
				.thenThrow(new BadCredentialsException("Bad credentials"));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "employeeNumber": "EMP-001",
								  "password": "incorrecta"
								}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void login_conCamposVaciosDebeRetornar400() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "employeeNumber": "",
								  "password": ""
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.employeeNumber").exists())
				.andExpect(jsonPath("$.fieldErrors.password").exists());
	}
}