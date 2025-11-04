package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.VetSpecialtyDTO;
import com.tecsup.petclinic.exceptions.VetSpecialtyNotFoundException;

import java.util.List;

public interface VetSpecialtyService {

    List<VetSpecialtyDTO> findAll();

    VetSpecialtyDTO findById(Integer vetId, Integer specialtyId) throws VetSpecialtyNotFoundException;

    VetSpecialtyDTO create(VetSpecialtyDTO dto);

    VetSpecialtyDTO update(VetSpecialtyDTO dto) throws VetSpecialtyNotFoundException;

    void delete(Integer vetId, Integer specialtyId) throws VetSpecialtyNotFoundException;
}
