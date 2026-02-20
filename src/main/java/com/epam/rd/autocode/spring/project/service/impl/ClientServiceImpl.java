package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
//    private final Logger logger = LoggerFactory.getLogger(ClientServiceImpl.class);

    public ClientServiceImpl(ClientRepository clientRepository, @Qualifier("myModelMapper")ModelMapper modelMapper) {
        this.clientRepository = clientRepository;
        this.modelMapper = modelMapper;
    }

    private ClientDTO convertToDto(Client client) {
        ClientDTO clientDTO = modelMapper.map(client, ClientDTO.class);
        clientDTO.setName(client.getName());
        clientDTO.setEmail(client.getEmail());
        clientDTO.setPassword(client.getPassword());
        clientDTO.setBalance(client.getBalance());
        return clientDTO;
    }

    @Transactional
    @Override
    public List<ClientDTO> getAllClients() {
        log.info("Attempting to show all clients");
        return clientRepository.findAll().stream()
                .map(this::convertToDto).toList();
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        log.info("Attempting to show client with email: {}", email);
        return convertToDto(clientRepository.findByEmail(email).orElseThrow(() ->
                new NotFoundException("Email " + email + " not found")));
    }

    @Override
    public ClientDTO updateClientByEmail(String email, ClientDTO client) {
        Client existingClient = clientRepository.findByEmail(email)
                .orElseThrow(()-> new NotFoundException("Email " + email + " not found"));

        log.info("Attempting to update client {} with email: {}",
                existingClient.getName(), existingClient.getEmail());

        existingClient.setName(client.getName());
        existingClient.setEmail(client.getEmail());
        existingClient.setPassword(client.getPassword());
        existingClient.setBalance(client.getBalance());

        log.info("Client was successfully updated, updated data client name: {}, email: {} ",
                existingClient.getName(), existingClient.getEmail());
        return convertToDto(clientRepository.save(existingClient));
    }

    @Override
    public void deleteClientByEmail(String email) {
        log.info("Attempting to delete client with email: {}", email);
        Client existingClient = clientRepository.findByEmail(email).
                orElseThrow(()-> new NotFoundException("Email " + email + " not found"));
        clientRepository.delete(existingClient);
    }

    @Override
    public ClientDTO addClient(ClientDTO client) {
        log.trace("Attempting to add client with email: {}", client.getEmail());

        if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
            log.error("Failed to add: email {} already exists", client.getEmail());
            throw new AlreadyExistException("Client with email "  + client.getEmail() + " already exists");
        }

        Client clientEntity = modelMapper.map(client, Client.class);

        Client savedClient = clientRepository.save(clientEntity);
        log.info("Client with email {} was successfully saved with ID: {}",
                savedClient.getEmail(), savedClient.getId());
        client = convertToDto(savedClient);
        return client;
    }
}
