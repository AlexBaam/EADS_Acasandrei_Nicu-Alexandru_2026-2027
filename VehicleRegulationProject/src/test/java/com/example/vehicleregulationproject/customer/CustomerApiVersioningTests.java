package com.example.vehicleregulationproject.customer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Lab 5 Advanced: checks HATEOAS links and API versioning over real HTTP (MockMvc).
 *
 * DIRECT_DEPENDENCIES starts the customer module plus the modules it depends on
 * (identity for accounts/security, shared). The dev profile is active, so requests run
 * as the dev ADMIN. Needs the dev PostgreSQL database.
 */
@ApplicationModuleTest(mode = ApplicationModuleTest.BootstrapMode.DIRECT_DEPENDENCIES)
@AutoConfigureMockMvc
class CustomerApiVersioningTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    CustomerService customerService;

    UUID customerId;

    @BeforeEach
    void createCustomer() {
        String email = "versioning-" + UUID.randomUUID() + "@test.ro";
        customerId = customerService.registerCustomer(
                new RegisterCustomerRequest("Test Customer", email, "secret123", "0700000001", "Str. Test 1")
        ).getId();
    }

    @AfterEach
    void deleteCustomer() {
        customerService.deleteCustomer(customerId);
    }

    @Test
    void v1IsDeprecatedAndPointsToV2() throws Exception {
        mvc.perform(get("/api/v1/customers/{id}", customerId).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string("Deprecation", "@1796083200"))
                .andExpect(header().string("Sunset", "Wed, 30 Jun 2027 23:59:59 GMT"))
                .andExpect(header().string("Link", containsString("/api/v2/customers/" + customerId)))
                .andExpect(jsonPath("$.name").value("Test Customer"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/v1/customers/" + customerId)))
                .andExpect(jsonPath("$._links.deliveries.href", endsWith("/api/v1/customers/" + customerId + "/deliveries")))
                .andExpect(jsonPath("$._links['successor-version'].href", endsWith("/api/v2/customers/" + customerId)));
    }

    @Test
    void v2IsCurrentAndUsesNewFieldNames() throws Exception {
        mvc.perform(get("/api/v2/customers/{id}", customerId).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Deprecation"))
                .andExpect(header().doesNotExist("Sunset"))
                .andExpect(jsonPath("$.fullName").value("Test Customer"))
                .andExpect(jsonPath("$.name").doesNotExist())
                .andExpect(jsonPath("$.latitude").exists())
                .andExpect(jsonPath("$._links.deliveries.href", endsWith("/api/v2/customers/" + customerId + "/deliveries")));
    }

    @Test
    void v2CustomerCanBeReadAsXml() throws Exception {
        mvc.perform(get("/api/v2/customers/{id}", customerId).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/customer/fullName").string("Test Customer"));
    }

    @Test
    void customerListIsAHalCollection() throws Exception {
        mvc.perform(get("/api/v2/customers").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.customers").isArray())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/v2/customers")));
    }
}
