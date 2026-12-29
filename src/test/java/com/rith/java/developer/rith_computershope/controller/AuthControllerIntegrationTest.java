package com.rith.java.developer.rith_computershope.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthControllerIntegrationTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	UserRepository userRepository;

	@Autowired
	PasswordEncoder passwordEncoder;

	@BeforeEach
	public void setUp() {
		userRepository.deleteAll();
		saveUser("admin", "admin123", Role.ADMIN, true);
		saveUser("saler", "saler123", Role.SALER, true);
		saveUser("disableduser", "secret123", Role.SALER, false);
	}

	private User saveUser(String username, String rawPassword, Role role, boolean enabled) {
		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(rawPassword));
		user.setRole(role);
		user.setEnabled(enabled);
		return userRepository.save(user);
	}

	private String loginAndGetToken(String username, String password) throws Exception {
		String body = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
		MvcResult result = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isOk())
				.andReturn();
		String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
		return token;
	}

	@Test
	public void loginWithValidCredentialsReturnsTokenAndCanAccessMeTest() throws Exception {
		//Given
		String body = "{\"username\":\"admin\",\"password\":\"admin123\"}";
		//When
		MvcResult result = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.username").value("admin"))
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andReturn();
		String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");

		//Then: use the JWT on a protected endpoint
		mockMvc.perform(get("/auth/me")
				.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("admin"))
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	public void loginWithWrongPasswordReturns401JsonTest() throws Exception {
		//Given
		String body = "{\"username\":\"admin\",\"password\":\"wrong-password\"}";
		//When + Then
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.message").value("Invalid username or password"));
	}

	@Test
	public void loginDisabledUserReturns401Test() throws Exception {
		//Given
		String body = "{\"username\":\"disableduser\",\"password\":\"secret123\"}";
		//When + Then
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Account is disabled"));
	}

	@Test
	public void userDisabledAfterTokenIssuedCannotAccessProtectedApiTest() throws Exception {
		//Given
		String token = loginAndGetToken("saler", "saler123");
		User saler = userRepository.findByUsername("saler").orElseThrow();
		saler.setEnabled(false);
		userRepository.save(saler);

		//When + Then
		mockMvc.perform(get("/auth/me")
				.header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized());
	}

	@Test
	public void publicRegisterCreatesSalerEvenIfAdminRoleRequestedAndNeverExposesPasswordTest() throws Exception {
		//Given: malicious client tries to self-assign ADMIN
		String body = "{\"username\":\"publicuser\",\"password\":\"secret123\",\"role\":\"ADMIN\"}";
		//When + Then
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value("publicuser"))
				.andExpect(jsonPath("$.role").value("SALER"))
				.andExpect(jsonPath("$.password").doesNotExist());

		User saved = userRepository.findByUsername("publicuser").orElseThrow();
		assertEquals(Role.SALER, saved.getRole());
		assertTrue(passwordEncoder.matches("secret123", saved.getPassword()));

		// And the new user can log in and receive a working token
		String token = loginAndGetToken("publicuser", "secret123");
		mockMvc.perform(get("/products").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
	}

	@Test
	public void registerValidationAndDuplicateErrorsReturnJsonTest() throws Exception {
		//Given
		String duplicate = "{\"username\":\"saler\",\"password\":\"secret123\"}";
		String shortPass = "{\"username\":\"otheruser\",\"password\":\"123\"}";
		//When + Then
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(duplicate))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Username 'saler' already exists"));

		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(shortPass))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password must be at least 6 characters"));
	}

	@Test
	public void protectedEndpointsRejectMissingOrInvalidTokenWith401Test() throws Exception {
		//Given + When + Then
		mockMvc.perform(get("/brands"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.message").exists());

		mockMvc.perform(get("/products").header("Authorization", "Bearer invalid.token.here"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/users"))
				.andExpect(status().isUnauthorized());

		// Product image bytes are public for <img src>, but uploading still needs a token
		mockMvc.perform(get("/images/999999"))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/images/not-a-number"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(post("/images"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/reports"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	public void swaggerAndOpenApiArePublicAndContainJwtSecuritySchemeTest() throws Exception {
		//Given + When + Then
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
				.andExpect(jsonPath("$.paths['/auth/login']").exists());
	}
}
