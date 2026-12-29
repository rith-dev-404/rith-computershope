package com.rith.java.developer.rith_computershope.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.rith.java.developer.rith_computershope.entity.Brand;
import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.Sale;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.repository.BrandRepository;
import com.rith.java.developer.rith_computershope.repository.SaleRepository;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class RoleAuthorizationIntegrationTest {

	@Autowired
	MockMvc mockMvc;
	@Autowired
	UserRepository userRepository;
	@Autowired
	PasswordEncoder passwordEncoder;
	@Autowired
	BrandRepository brandRepository;
	@Autowired
	SaleRepository saleRepository;

	String adminToken;
	String staffToken;
	String salerToken;
	Integer brandId;
	Integer saleId;
	Integer salerId;

	@BeforeEach
	public void setUp() throws Exception {
		userRepository.deleteAll();
		brandRepository.deleteAll();
		saleRepository.deleteAll();

		saveUser("adminUser", "password123", Role.ADMIN);
		User staff = saveUser("staffUser", "password123", Role.STAFF);
		User saler = saveUser("salerUser", "password123", Role.SALER);
		salerId = saler.getId();

		Brand brand = new Brand();
		brand.setName("TestBrand");
		brandId = brandRepository.save(brand).getId();

		Sale sale = new Sale();
		sale.setSoldDate(LocalDateTime.now());
		saleId = saleRepository.save(sale).getId();

		adminToken = loginAndGetToken("adminUser", "password123");
		staffToken = loginAndGetToken("staffUser", "password123");
		salerToken = loginAndGetToken("salerUser", "password123");
	}

	private User saveUser(String username, String rawPassword, Role role) {
		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(rawPassword));
		user.setRole(role);
		user.setEnabled(true);
		return userRepository.save(user);
	}

	private String loginAndGetToken(String username, String password) throws Exception {
		String body = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
		MvcResult result = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isOk())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}

	@Test
	public void adminCanManageUsersAndEverythingElseTest() throws Exception {
		// User management: only ADMIN
		mockMvc.perform(get("/users").header("Authorization", bearer(adminToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.list[0].password").doesNotExist());

		MvcResult createResult = mockMvc.perform(post("/users")
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"newstaff\",\"password\":\"staff123\",\"role\":\"STAFF\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("STAFF"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andReturn();

		Integer newUserId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

		// Update role of saler -> ADMIN
		mockMvc.perform(put("/users/" + salerId)
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"ADMIN\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));

		// Invalid role string -> 400 with our JSON error
		mockMvc.perform(post("/users")
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"badrole\",\"password\":\"secret123\",\"role\":\"SUPERADMIN\"}"))
				.andExpect(status().isBadRequest());

		// Brand CRUD including DELETE
		mockMvc.perform(post("/brands")
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"HP\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(put("/brands/" + brandId)
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"UpdatedBrand\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/brands/" + brandId)
				.header("Authorization", bearer(adminToken)))
				.andExpect(status().isOk());

		// Imports, image upload, sales CRUD
		mockMvc.perform(get("/product-imports").header("Authorization", bearer(adminToken)))
				.andExpect(status().isOk());
		MockMultipartFile file = new MockMultipartFile("file", "laptop.png", "image/png", new byte[] { 1, 2, 3 });
		mockMvc.perform(multipart("/images").file(file).header("Authorization", bearer(adminToken)))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/sales")
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"soldDate\":\"2026-12-29T10:00:00\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(put("/sales/" + saleId)
				.header("Authorization", bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"soldDate\":\"2026-12-30T10:00:00\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/sales/" + saleId)
				.header("Authorization", bearer(adminToken)))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/users/" + newUserId)
				.header("Authorization", bearer(adminToken)))
				.andExpect(status().isOk());
	}

	@Test
	public void staffCanManageInventoryAndSalesButNotUsersOrDeleteTest() throws Exception {
		// Inventory create & update allowed
		mockMvc.perform(post("/brands")
				.header("Authorization", bearer(staffToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Lenovo\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(put("/brands/" + brandId)
				.header("Authorization", bearer(staffToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"StaffUpdated\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/products").header("Authorization", bearer(staffToken)))
				.andExpect(status().isOk());

		// Image upload allowed
		MockMultipartFile file = new MockMultipartFile("file", "keyboard.png", "image/png", new byte[] { 1, 2, 3 });
		mockMvc.perform(multipart("/images").file(file).header("Authorization", bearer(staffToken)))
				.andExpect(status().isCreated());

		// Product imports allowed for STAFF (reaches service: non-existent product -> 404, NOT 401/403)
		mockMvc.perform(get("/product-imports").header("Authorization", bearer(staffToken)))
				.andExpect(status().isOk());
		mockMvc.perform(post("/product-imports")
				.header("Authorization", bearer(staffToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"productId\":999999,\"importUnit\":5}"))
				.andExpect(status().isNotFound());

		// Sales create/view/update allowed, delete forbidden
		mockMvc.perform(post("/sales")
				.header("Authorization", bearer(staffToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"soldDate\":\"2026-12-29T10:00:00\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/sales").header("Authorization", bearer(staffToken)))
				.andExpect(status().isOk());
		mockMvc.perform(put("/sales/" + saleId)
				.header("Authorization", bearer(staffToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"soldDate\":\"2026-12-30T10:00:00\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(delete("/sales/" + saleId)
				.header("Authorization", bearer(staffToken)))
				.andExpect(status().isForbidden());

		// DELETE and user management forbidden
		mockMvc.perform(delete("/brands/" + brandId)
				.header("Authorization", bearer(staffToken)))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/users").header("Authorization", bearer(staffToken)))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/users")
				.header("Authorization", bearer(staffToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"hacker\",\"password\":\"secret123\",\"role\":\"ADMIN\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	public void salerCanOnlyViewCatalogAndCreateOrViewSalesTest() throws Exception {
		// Catalog read allowed
		mockMvc.perform(get("/brands").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/products").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/models").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/colors").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());

		// Sales & sale-details create and view allowed
		mockMvc.perform(post("/sales")
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"soldDate\":\"2026-12-29T10:00:00\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/sales").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/sales/" + saleId).header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/sales/" + saleId + "/details").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());
		mockMvc.perform(get("/sale-details").header("Authorization", bearer(salerToken)))
				.andExpect(status().isOk());

		// Catalog write forbidden
		mockMvc.perform(post("/brands")
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"ForbiddenBrand\"}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(put("/brands/" + brandId)
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"ForbiddenBrand\"}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(delete("/brands/" + brandId)
				.header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/products")
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"ForbiddenProduct\"}"))
				.andExpect(status().isForbidden());

		// Stock imports and image uploads forbidden for SALER
		mockMvc.perform(get("/product-imports").header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/product-imports")
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"productId\":999999,\"importUnit\":5}"))
				.andExpect(status().isForbidden());
		MockMultipartFile file = new MockMultipartFile("file", "mouse.png", "image/png", new byte[] { 1, 2, 3 });
		mockMvc.perform(multipart("/images").file(file).header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());

		// Sale update & delete forbidden for SALER
		mockMvc.perform(put("/sales/" + saleId)
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"soldDate\":\"2026-12-30T10:00:00\"}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(delete("/sales/" + saleId)
				.header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());

		// Sale-detail PUT forbidden for SALER, POST passes security
		mockMvc.perform(put("/sale-details/999999")
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"unit\":1}"))
				.andExpect(status().isForbidden());
		// POST /sale-details passes security (reaches service: non-existent product -> 404, NOT 401/403)
		mockMvc.perform(post("/sale-details")
				.header("Authorization", bearer(salerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(String.format("{\"saleId\":%d,\"productId\":999999,\"unit\":1,\"amount\":10}", saleId)))
				.andExpect(status().isNotFound());

		// Reports restricted to ADMIN/STAFF (controller now present; saler gets 403)
		mockMvc.perform(get("/reports").header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/reports").header("Authorization", bearer(staffToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.list").isArray());
		mockMvc.perform(get("/reports").header("Authorization", bearer(adminToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.list").isArray());

		// User management forbidden
		mockMvc.perform(get("/users").header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/users/" + salerId).header("Authorization", bearer(salerToken)))
				.andExpect(status().isForbidden());
	}
}
