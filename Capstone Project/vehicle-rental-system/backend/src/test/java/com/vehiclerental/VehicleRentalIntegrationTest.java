package com.vehiclerental;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VehicleRentalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullEndToEndWorkflow() throws Exception {
        // 1. Admin login with default BCrypt credentials
        MvcResult adminLoginRes = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identifier":"admin","password":"Admin@123","expectedRole":"ADMIN"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) adminLoginRes.getRequest().getSession(false);
        assertNotNull(adminSession);

        // 2. Unauthenticated access to admin endpoints is 401
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());

        // 3. Create Category, Brand, Vehicle, Coupon
        MvcResult catRes = mockMvc.perform(post("/api/admin/categories").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"SUV","description":"Sport Utility Vehicles","active":true}
                """))
                .andExpect(status().isCreated())
                .andReturn();
        long catId = objectMapper.readTree(catRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult brRes = mockMvc.perform(post("/api/admin/brands").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Toyota","country":"Japan","active":true}
                """))
                .andExpect(status().isCreated())
                .andReturn();
        long brandId = objectMapper.readTree(brRes.getResponse().getContentAsString()).get("id").asLong();

        String vehPayload = String.format("""
            {
              "name":"Toyota RAV4 Hybrid",
              "brandId":%d,
              "categoryId":%d,
              "model":"RAV4 2025",
              "registrationNumber":"KA-99-ZZ-0001",
              "fuelType":"Hybrid",
              "transmission":"Automatic",
              "seatingCapacity":5,
              "manufacturingYear":2025,
              "dailyPrice":80.00,
              "hourlyPrice":12.00,
              "status":"AVAILABLE"
            }
            """, brandId, catId);
        MvcResult vehRes = mockMvc.perform(post("/api/admin/vehicles").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(vehPayload))
                .andExpect(status().isCreated())
                .andReturn();
        long vehicleId = objectMapper.readTree(vehRes.getResponse().getContentAsString()).get("id").asLong();

        String couponPayload = String.format("""
            {
              "code":"TEST10",
              "description":"10 percent off",
              "discountType":"PERCENTAGE",
              "discountValue":10.00,
              "minBookingAmount":50.00,
              "validFrom":"%s",
              "validUntil":"%s",
              "active":true
            }
            """, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30));
        mockMvc.perform(post("/api/admin/coupons").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(couponPayload))
                .andExpect(status().isCreated());

        // 4. Register Customer
        MvcResult custRegRes = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "fullName":"Alice Tester",
                      "email":"alice@test.com",
                      "password":"Password@123",
                      "phone":"555-111-2222",
                      "drivingLicenseNumber":"DL-ALICE-001"
                    }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andReturn();
        MockHttpSession custSession = (MockHttpSession) custRegRes.getRequest().getSession(false);

        // 5. Customer is forbidden from admin routes
        mockMvc.perform(get("/api/admin/dashboard").session(custSession))
                .andExpect(status().isForbidden());

        // 6. Create Booking (2 days @ $80 = $160, 10% coupon = -$16 => $144 + 10% tax $14.40 = $158.40)
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime pickup = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime ret = pickup.plusDays(2);
        String bookingPayload = String.format("""
            {
              "vehicleId":%d,
              "pickupDatetime":"%s",
              "returnDatetime":"%s",
              "pickupLocation":"Airport",
              "dropoffLocation":"Airport",
              "rentalMode":"DAILY",
              "couponCode":"TEST10"
            }
            """, vehicleId, pickup.format(fmt), ret.format(fmt));
        MvcResult bkRes = mockMvc.perform(post("/api/customer/bookings").session(custSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookingPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(158.40))
                .andReturn();
        long bookingId = objectMapper.readTree(bkRes.getResponse().getContentAsString()).get("id").asLong();

        // 7. Overlapping booking must be rejected with 409 Conflict
        String overlapPayload = String.format("""
            {
              "vehicleId":%d,
              "pickupDatetime":"%s",
              "returnDatetime":"%s",
              "pickupLocation":"Hub",
              "dropoffLocation":"Hub",
              "rentalMode":"DAILY"
            }
            """, vehicleId, pickup.plusHours(6).format(fmt), ret.plusHours(6).format(fmt));
        mockMvc.perform(post("/api/customer/bookings").session(custSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(overlapPayload))
                .andExpect(status().isConflict());

        // 8. Admin confirms & activates booking -> vehicle becomes BOOKED
        mockMvc.perform(post("/api/admin/bookings/" + bookingId + "/confirm").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        mockMvc.perform(get("/api/vehicles/" + vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BOOKED"));

        mockMvc.perform(post("/api/admin/bookings/" + bookingId + "/activate").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // 9. Customer pays booking & views receipt
        MvcResult payRes = mockMvc.perform(post("/api/customer/payments/pay").session(custSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.format("""
                    {"bookingId":%d,"paymentMethod":"CARD"}
                """, bookingId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andReturn();
        long paymentId = objectMapper.readTree(payRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/customer/payments/" + paymentId + "/receipt").session(custSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receiptNumber").exists());

        // 10. Admin processes return 2 hours late with $20 damage fee -> lateFee = 2 * (12 * 1.5) = $36
        String returnPayload = String.format("""
            {
              "returnedAt":"%s",
              "conditionStatus":"MINOR_DAMAGE",
              "fuelLevel":"3/4",
              "odometerReading":15200,
              "damageFee":20.00,
              "damageNotes":"Small scratch on bumper"
            }
            """, ret.plusHours(2).format(fmt));
        MvcResult retRes = mockMvc.perform(post("/api/admin/bookings/" + bookingId + "/return").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(returnPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.lateFee").value(36.00))
                .andExpect(jsonPath("$.damageFee").value(20.00))
                .andReturn();
        JsonNode retNode = objectMapper.readTree(retRes.getResponse().getContentAsString());
        assertEquals("MINOR_DAMAGE", retNode.get("returnCondition").asText());

        // Vehicle returns to AVAILABLE
        mockMvc.perform(get("/api/vehicles/" + vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // 11. Maintenance IN_PROGRESS puts vehicle in MAINTENANCE; COMPLETED restores AVAILABLE
        String maintPayload = String.format("""
            {
              "vehicleId":%d,
              "title":"Bumper repaint",
              "serviceType":"Bodywork",
              "cost":150.00,
              "serviceDate":"%s",
              "status":"IN_PROGRESS"
            }
            """, vehicleId, LocalDate.now());
        MvcResult mRes = mockMvc.perform(post("/api/admin/maintenance").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(maintPayload))
                .andExpect(status().isCreated())
                .andReturn();
        long maintId = objectMapper.readTree(mRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/vehicles/" + vehicleId))
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));

        mockMvc.perform(patch("/api/admin/maintenance/" + maintId + "/status").session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"status":"COMPLETED"}
                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/vehicles/" + vehicleId))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // 12. Reports & CSV Export
        mockMvc.perform(get("/api/admin/reports/revenue?period=monthly").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTransactions").value(1));

        mockMvc.perform(get("/api/admin/reports/export/csv?type=revenue&period=monthly").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        mockMvc.perform(get("/api/admin/reports/export/csv?type=bookings").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        // 13. Custom Admin registration & login with user-chosen credentials
        MvcResult customAdminReg = mockMvc.perform(post("/api/auth/register-admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "fullName":"Custom Admin",
                      "username":"mycustomadmin",
                      "email":"customadmin@test.com",
                      "password":"MyOwnPassword@99"
                    }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.username").value("mycustomadmin"))
                .andReturn();
        MockHttpSession customAdminSession = (MockHttpSession) customAdminReg.getRequest().getSession(false);
        assertNotNull(customAdminSession);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identifier":"mycustomadmin","password":"MyOwnPassword@99","expectedRole":"ADMIN"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(get("/api/admin/admins").session(customAdminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // 14. Static HTML pages served directly from embedded Tomcat
        mockMvc.perform(get("/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/vehicles.html")).andExpect(status().isOk());
        mockMvc.perform(get("/admin-dashboard.html")).andExpect(status().isOk());
    }
}
