package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.VetSpecialtyDTO;
import com.tecsup.petclinic.entities.VetSpecialty;
import com.tecsup.petclinic.entities.VetSpecialtyId;
import com.tecsup.petclinic.exceptions.VetSpecialtyNotFoundException;
import com.tecsup.petclinic.repositories.VetSpecialtyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class VetSpecialtyServiceImpl implements VetSpecialtyService {

    private final VetSpecialtyRepository repository;

    public VetSpecialtyServiceImpl(VetSpecialtyRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<VetSpecialtyDTO> findAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public VetSpecialtyDTO findById(Integer vetId, Integer specialtyId) throws VetSpecialtyNotFoundException {
        VetSpecialtyId id = new VetSpecialtyId(vetId, specialtyId);
        Optional<VetSpecialty> opt = repository.findById(id);
        if (opt.isEmpty()) {
            throw new VetSpecialtyNotFoundException("VetSpecialty not found: (" + vetId + "," + specialtyId + ")");
        }
        return toDto(opt.get());
    }

    @Override
    public VetSpecialtyDTO create(VetSpecialtyDTO dto) {
        VetSpecialty entity = toEntity(dto);
        VetSpecialty saved = repository.save(entity);
        return toDto(saved);
    }

    @Override
    public VetSpecialtyDTO update(VetSpecialtyDTO dto) throws VetSpecialtyNotFoundException {
        VetSpecialtyId id = new VetSpecialtyId(dto.getVetId(), dto.getSpecialtyId());
        if (!repository.existsById(id)) {
            throw new VetSpecialtyNotFoundException("VetSpecialty not found: (" + dto.getVetId() + "," + dto.getSpecialtyId() + ")");
        }
        VetSpecialty entity = toEntity(dto);
        VetSpecialty saved = repository.save(entity);
        return toDto(saved);
    }

    @Override
    public void delete(Integer vetId, Integer specialtyId) throws VetSpecialtyNotFoundException {
        VetSpecialtyId id = new VetSpecialtyId(vetId, specialtyId);
        if (!repository.existsById(id)) {
            throw new VetSpecialtyNotFoundException("VetSpecialty not found: (" + vetId + "," + specialtyId + ")");
        }
        repository.deleteById(id);
    }

    private VetSpecialtyDTO toDto(VetSpecialty e) {
        return VetSpecialtyDTO.builder()
                .vetId(e.getVetId())
                .specialtyId(e.getSpecialtyId())
                .certificationDate(e.getCertificationDate() != null ? e.getCertificationDate().toString() : null)
                .yearsExperience(e.getYearsExperience())
                .isPrimary(e.getIsPrimary())
                .notes(e.getNotes())
                .build();
    }

    private VetSpecialty toEntity(VetSpecialtyDTO d) {
        VetSpecialty e = new VetSpecialty();
        e.setVetId(d.getVetId());
        e.setSpecialtyId(d.getSpecialtyId());
        e.setCertificationDate(d.getCertificationDate() != null && !d.getCertificationDate().isEmpty()
                ? LocalDate.parse(d.getCertificationDate()) : null);
        e.setYearsExperience(d.getYearsExperience());
        e.setIsPrimary(d.getIsPrimary());
        e.setNotes(d.getNotes());
        return e;
    }
}
