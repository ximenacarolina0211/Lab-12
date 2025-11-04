package com.tecsup.petclinic.webs;

import com.tecsup.petclinic.dtos.VetSpecialtyDTO;
import com.tecsup.petclinic.exceptions.VetSpecialtyNotFoundException;
import com.tecsup.petclinic.services.VetSpecialtyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
public class VetSpecialtyController {

    private final VetSpecialtyService service;

    public VetSpecialtyController(VetSpecialtyService service) {
        this.service = service;
    }

    @GetMapping("/vet-specialties")
    public ResponseEntity<List<VetSpecialtyDTO>> findAll() {
        List<VetSpecialtyDTO> list = service.findAll();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/vet-specialties/{vetId}/{specialtyId}")
    public ResponseEntity<VetSpecialtyDTO> findById(@PathVariable Integer vetId,
                                                    @PathVariable Integer specialtyId) {
        try {
            VetSpecialtyDTO dto = service.findById(vetId, specialtyId);
            return ResponseEntity.ok(dto);
        } catch (VetSpecialtyNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/vet-specialties")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<VetSpecialtyDTO> create(@RequestBody VetSpecialtyDTO dto) {
        VetSpecialtyDTO created = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/vet-specialties/{vetId}/{specialtyId}")
    public ResponseEntity<VetSpecialtyDTO> update(@PathVariable Integer vetId,
                                                  @PathVariable Integer specialtyId,
                                                  @RequestBody VetSpecialtyDTO dto) {
        try {
            dto.setVetId(vetId);
            dto.setSpecialtyId(specialtyId);
            VetSpecialtyDTO updated = service.update(dto);
            return ResponseEntity.ok(updated);
        } catch (VetSpecialtyNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/vet-specialties/{vetId}/{specialtyId}")
    public ResponseEntity<String> delete(@PathVariable Integer vetId,
                                         @PathVariable Integer specialtyId) {
        try {
            service.delete(vetId, specialtyId);
            return ResponseEntity.ok(" Delete IDs : (" + vetId + "," + specialtyId + ")");
        } catch (VetSpecialtyNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
