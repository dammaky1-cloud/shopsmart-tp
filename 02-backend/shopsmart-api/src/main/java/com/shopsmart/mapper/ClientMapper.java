package com.shopsmart.mapper;

import com.shopsmart.dto.ClientRequestDTO;
import com.shopsmart.dto.ClientResponseDTO;
import com.shopsmart.entity.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {
    public Client toEntity(ClientRequestDTO dto) {
        Client entity = new Client();
        copy(dto, entity);
        return entity;
    }

    public void copy(ClientRequestDTO dto, Client entity) {
        entity.setNom(dto.nom());
        entity.setPrenom(dto.prenom());
        entity.setEmail(dto.email());
        entity.setTelephone(dto.telephone());
    }

    public ClientResponseDTO toResponse(Client entity) {
        return new ClientResponseDTO(entity.getId(), entity.getNom(), entity.getPrenom(), entity.getEmail(), entity.getTelephone());
    }
}
