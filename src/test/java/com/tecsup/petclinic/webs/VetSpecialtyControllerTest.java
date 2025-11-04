package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.VetSpecialtyDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ActiveProfiles;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:petclinic;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false",
        "spring.datasource.hikari.jdbc-url=jdbc:h2:mem:petclinic;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.hikari.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.sql.init.mode=always",
        "spring.test.database.replace=NONE",
        "spring.profiles.active=h2"
})
@ActiveProfiles("h2")
public class VetSpecialtyControllerTest {

    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testFindAllVetSpecialties() throws Exception {
        this.mockMvc.perform(get("/vet-specialties"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$[0].vetId").exists());
    }

    @Test
    public void testFindVetSpecialtyOK() throws Exception {
        // From data.sql we have (2,1)
        this.mockMvc.perform(get("/vet-specialties/2/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vetId", is(2)))
                .andExpect(jsonPath("$.specialtyId", is(1)))
                .andExpect(jsonPath("$.isPrimary").isBoolean());
    }

    @Test
    public void testFindVetSpecialtyKO() throws Exception {
        mockMvc.perform(get("/vet-specialties/9999/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreateVetSpecialty() throws Exception {
        Integer VET_ID = 1;
        Integer SPEC_ID = 2; // pair (1,2) is not present in data.sql

        VetSpecialtyDTO dto = VetSpecialtyDTO.builder()
                .vetId(VET_ID)
                .specialtyId(SPEC_ID)
                .certificationDate("2020-01-01")
                .yearsExperience(3)
                .isPrimary(true)
                .notes("integration test create")
                .build();

        this.mockMvc.perform(post("/vet-specialties")
                        .content(om.writeValueAsString(dto))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vetId", is(VET_ID)))
                .andExpect(jsonPath("$.specialtyId", is(SPEC_ID)))
                .andExpect(jsonPath("$.certificationDate", is("2020-01-01")))
                .andExpect(jsonPath("$.yearsExperience", is(3)))
                .andExpect(jsonPath("$.isPrimary", is(true)))
                .andExpect(jsonPath("$.notes", is("integration test create")));
    }

    @Test
    public void testUpdateVetSpecialty() throws Exception {
        Integer VET_ID = 1;
        Integer SPEC_ID = 2;

        // Ensure record exists via create
        VetSpecialtyDTO createDto = VetSpecialtyDTO.builder()
                .vetId(VET_ID)
                .specialtyId(SPEC_ID)
                .certificationDate("2020-01-01")
                .yearsExperience(3)
                .isPrimary(true)
                .notes("to update")
                .build();

        mockMvc.perform(post("/vet-specialties")
                        .content(om.writeValueAsString(createDto))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        // Update
        VetSpecialtyDTO updateDto = VetSpecialtyDTO.builder()
                .vetId(VET_ID)
                .specialtyId(SPEC_ID)
                .certificationDate("2021-05-10")
                .yearsExperience(5)
                .isPrimary(false)
                .notes("updated notes")
                .build();

        mockMvc.perform(put("/vet-specialties/" + VET_ID + "/" + SPEC_ID)
                        .content(om.writeValueAsString(updateDto))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.certificationDate", is("2021-05-10")))
                .andExpect(jsonPath("$.yearsExperience", is(5)))
                .andExpect(jsonPath("$.isPrimary", is(false)))
                .andExpect(jsonPath("$.notes", is("updated notes")));

        // Find
        mockMvc.perform(get("/vet-specialties/" + VET_ID + "/" + SPEC_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.certificationDate", is("2021-05-10")))
                .andExpect(jsonPath("$.yearsExperience", is(5)))
                .andExpect(jsonPath("$.isPrimary", is(false)))
                .andExpect(jsonPath("$.notes", is("updated notes")));
    }

    @Test
    public void testDeleteVetSpecialty() throws Exception {
        Integer VET_ID = 1;
        Integer SPEC_ID = 3; // ensure a different pair

        VetSpecialtyDTO dto = VetSpecialtyDTO.builder()
                .vetId(VET_ID)
                .specialtyId(SPEC_ID)
                .certificationDate("2019-12-12")
                .yearsExperience(2)
                .isPrimary(false)
                .notes("to delete")
                .build();

        ResultActions mvcActions = mockMvc.perform(post("/vet-specialties")
                        .content(om.writeValueAsString(dto))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        // Delete
        mockMvc.perform(delete("/vet-specialties/" + VET_ID + "/" + SPEC_ID))
                .andExpect(status().isOk());

        // KO delete non-existing
        mockMvc.perform(delete("/vet-specialties/9999/9999"))
                .andExpect(status().isNotFound());
    }
}
