
package com.ecommerce.order.integration.controller;

import com.ecommerce.customer.model.Customer;
import com.ecommerce.customer.repository.CustomerRepository;
import com.ecommerce.inventory.model.Inventory;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    private Product product;
    private Customer customer;

    @BeforeEach
    void setUp() {

        customer = new Customer();
        customer.setName("Test Customer");
        customer.setEmail("test-" + System.nanoTime() + "@example.com");
        customer.setPhone("9876543210");

        customer = customerRepository.save(customer);

        product = new Product();
        product.setName("Test Keyboard " + System.nanoTime());
        product.setPrice(1000.0);

        product = productRepository.save(product);

        // Create inventory for the test product
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setAvailableQuantity(1000);
        inventory.setReservedQuantity(0);

        inventoryRepository.save(inventory);
    }

    private String createOrderRequest(Long productId, int quantity) {
        return """
            {
                "customerId": %d,
                "items": [
                    {
                        "productId": %d,
                        "quantity": %d
                    }
                ]
            }
            """.formatted(customer.getId(), productId, quantity);
    }

    @Test
    void shouldPlaceOrderSuccessfully() throws Exception {

        String requestBody = createOrderRequest(product.getId(), 2);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").exists())
                .andExpect(jsonPath("$.totalAmount").value(2000.0))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.customerId").value(customer.getId()))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void shouldGetOrderByIdSuccessfully() throws Exception {

        String requestBody = createOrderRequest(product.getId(), 2);

        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long orderId = com.jayway.jsonpath.JsonPath
                .parse(response)
                .read("$.id", Long.class);

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.customerId").value(customer.getId()))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void shouldGetAllOrdersSuccessfully() throws Exception {

        String requestBody = createOrderRequest(product.getId(), 1);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.customerId == " +
                        customer.getId() + ")]").isNotEmpty());
    }

    @Test
    void shouldReturn404WhenProductDoesNotExist() throws Exception {

        String requestBody = createOrderRequest(999999L, 1);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Product not found with id: 999999"));
    }

    @Test
    void shouldRejectOrderWithEmptyItems() throws Exception {

        String requestBody = """
            {
                "customerId": %d,
                "items": []
            }
            """.formatted(customer.getId());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateOrderStatusSuccessfully() throws Exception {

        String requestBody = createOrderRequest(product.getId(), 1);

        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long orderId = com.jayway.jsonpath.JsonPath
                .parse(response)
                .read("$.id", Long.class);

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "status": "CONFIRMED"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
