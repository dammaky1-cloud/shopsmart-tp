package com.shopsmart.service;

import com.shopsmart.dto.ClientRequestDTO;
import com.shopsmart.dto.ClientResponseDTO;
import com.shopsmart.entity.Client;
import com.shopsmart.exception.BusinessException;
import com.shopsmart.exception.ResourceNotFoundException;
import com.shopsmart.mapper.ClientMapper;
import com.shopsmart.repository.ClientRepository;
import com.shopsmart.repository.CommandeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClientService {
    private final ClientRepository clientRepository;
    private final CommandeRepository commandeRepository;
    private final ClientMapper mapper;

    public ClientService(ClientRepository clientRepository, CommandeRepository commandeRepository,
                         ClientMapper mapper) {
        this.clientRepository = clientRepository;
        this.commandeRepository = commandeRepository;
        this.mapper = mapper;
    }

    public List<ClientResponseDTO> findAll() {
        return clientRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    public ClientResponseDTO findById(Long id) {
        return mapper.toResponse(getClient(id));
    }

    @Transactional
    public ClientResponseDTO create(ClientRequestDTO dto) {
        if (clientRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new BusinessException("Un client avec cet email existe déjà");
        }
        return mapper.toResponse(clientRepository.save(mapper.toEntity(dto)));
    }

    @Transactional
    public ClientResponseDTO update(Long id, ClientRequestDTO dto) {
        Client client = getClient(id);
        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(dto.email(), id)) {
            throw new BusinessException("Un client avec cet email existe déjà");
        }
        mapper.copy(dto, client);
        return mapper.toResponse(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = getClient(id);
        if (commandeRepository.existsByClientId(id)) {
            throw new BusinessException("Ce client possède des commandes et ne peut pas être supprimé");
        }
        clientRepository.delete(client);
    }

    private Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + id));
    }
}
