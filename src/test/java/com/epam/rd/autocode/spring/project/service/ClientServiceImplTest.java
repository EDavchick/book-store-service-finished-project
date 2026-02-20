package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientServiceImplTest {
    @Mock
    private ClientRepository clientRepository;
    @Spy
    private ModelMapper modelMapper = new ModelMapper();
    @InjectMocks
    private ClientServiceImpl clientService;
//    @BeforeEach
//    void setUp() {
//        clientService = new ClientServiceImpl(clientRepository, modelMapper);
//    }

    @Test
    void testGetAllClients(){
        // arrange
        List<Client> clients = List.of(
                new Client(1L, "wert@gg.com", "1234", "Maya", BigDecimal.valueOf(2000)),
                new Client(2L, "hdnm@kk.com", "0000", "Lena", BigDecimal.valueOf(3000))
        );
        when(clientRepository.findAll()).thenReturn(clients);

        // act
        List<ClientDTO> retrievedClientDTO = clientService.getAllClients();

        // assert
        assertNotNull(retrievedClientDTO);
        assertEquals(2, retrievedClientDTO.size());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void testGetClientByEmail() {
        // arrange
        Client client = new Client(1L, "wert@gg.com", "1234", "Maya", BigDecimal.valueOf(2000));
        when(clientRepository.findByEmail("wert@gg.com")).thenReturn(Optional.of(client));

        // act
        ClientDTO clientDTO = clientService.getClientByEmail("wert@gg.com");

        // assert
        assertNotNull(client);
        assertEquals("wert@gg.com", clientDTO.getEmail());
        assertEquals("1234", clientDTO.getPassword());
        assertEquals("Maya", clientDTO.getName());
        assertEquals(BigDecimal.valueOf(2000), clientDTO.getBalance());
        verify(clientRepository, times(1)).findByEmail("wert@gg.com");
    }

    @Test
    void testGetClientByEmail_EmailNotFound(){
        // arrange
        when(clientRepository.findByEmail("wert@gg.com")).thenReturn(Optional.empty());

        // act & assert
        assertThrows(NotFoundException.class,
                ()-> clientService.getClientByEmail("wert@gg.com"));
        verify(clientRepository, times(1)).findByEmail("wert@gg.com");
    }

    @Test
    void testUpdateClientByEmail() {
        // arrange
        Client existingClient = new Client(1L, "wert@gg.com", "1234", "Maya", BigDecimal.valueOf(2000));
        ClientDTO updatedClientDTOData = new ClientDTO("hdnm@kk.com",
                "0000", "Lena", BigDecimal.valueOf(3000));

        when(clientRepository.findByEmail("wert@gg.com")).thenReturn(Optional.of(existingClient));
        when(clientRepository.save(any(Client.class))).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0)
        );

        // act
        ClientDTO updatedClientDTO = clientService.updateClientByEmail("wert@gg.com", updatedClientDTOData);

        // assert
        assertNotNull(updatedClientDTO);
        assertEquals("hdnm@kk.com", updatedClientDTO.getEmail());
        assertEquals("0000", updatedClientDTO.getPassword());
        assertEquals("Lena", updatedClientDTO.getName());
        assertEquals(BigDecimal.valueOf(3000), updatedClientDTO.getBalance());

        verify(clientRepository).save(existingClient);
    }

    @Test
    void testDeleteClientByEmail() {
        // arrange
        Client existingClient = new Client(1L, "client_for_deleted@gg.com", "1234", "Maya", BigDecimal.valueOf(2000));
        when(clientRepository.findByEmail("client_for_deleted@gg.com")).thenReturn(Optional.of(existingClient));

        // act
        clientService.deleteClientByEmail("client_for_deleted@gg.com");

        // assert
        verify(clientRepository).delete(existingClient);
        verify(clientRepository).findByEmail("client_for_deleted@gg.com");
    }

    @Test
    void testAddClient() {
        // arrange
        ClientDTO newClientDto = new ClientDTO( "new_client@gg.com",
                "1234", "Maya", BigDecimal.valueOf(2000));
        Client newClient = new Client(1L, "new_client@gg.com",
                "1234", "Maya", BigDecimal.valueOf(2000));

        when(clientRepository.save(any(Client.class))).thenReturn(newClient);

        // act
        ClientDTO addedClient = clientService.addClient(newClientDto);

        // assert
        assertNotNull(addedClient);
        assertNotNull(newClient.getId());
        assertEquals(newClientDto.getEmail(), addedClient.getEmail());
        assertEquals(newClientDto.getPassword(), addedClient.getPassword());
        assertEquals(newClientDto.getName(), addedClient.getName());
        assertEquals(newClientDto.getBalance(), addedClient.getBalance());

        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void testAddClient_ClientAlreadyExistException() {
        // arrange
        String email = "already_existing_email@gg.com";
        ClientDTO newClientDto = new ClientDTO( "already_existing_email@gg.com",
                "1234", "Maya", BigDecimal.valueOf(2000));

        Client existingClient = new Client(1L, "already_existing_email@gg.com",
                "1234", "Maya", BigDecimal.valueOf(2000));

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(existingClient));

        // act && assert
        assertThrows(AlreadyExistException.class, ()-> clientService.addClient(newClientDto)
        , "AlreadyExistException was expected");
        verify(clientRepository, never()).save(any());
    }

    @Test
    void testConvertClientToClientDto(){
        // arrange
        Client client = new Client(1L, "wert@gg.com", "1234", "Maya", BigDecimal.valueOf(2000));

        // act
        ClientDTO clientDTO = modelMapper.map(client, ClientDTO.class);

        // assert
        assertEquals(client.getEmail(), clientDTO.getEmail());
        assertEquals(client.getPassword(), clientDTO.getPassword());
        assertEquals(client.getName(), clientDTO.getName());
        assertEquals(client.getBalance(), clientDTO.getBalance());
    }
}
