package com.aquent.crudapp.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Path;
import javax.validation.Validator;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import com.aquent.crudapp.person.Person;

/**
 * Unit tests for {@link DefaultClientService}.
 */
@RunWith(MockitoJUnitRunner.class)
public class DefaultClientServiceTest {

    @Mock
    private ClientDao clientDao;

    @Mock
    private Validator validator;

    private DefaultClientService clientService;

    @Before
    public void setUp() {
        clientService = new DefaultClientService(clientDao, validator);
    }

    @Test
    public void testListClients() {
        // Given
        List<Client> expectedClients = new ArrayList<>();
        Client client = new Client();
        client.setClientId(1);
        client.setCompanyName("Test Company");
        expectedClients.add(client);
        
        when(clientDao.listClients()).thenReturn(expectedClients);

        // When
        List<Client> result = clientService.listClients();

        // Then
        assertEquals(expectedClients, result);
        verify(clientDao).listClients();
    }

    @Test
    public void testReadClient() {
        // Given
        Integer clientId = 1;
        Client expectedClient = new Client();
        expectedClient.setClientId(clientId);
        expectedClient.setCompanyName("Test Company");
        
        when(clientDao.readClient(clientId)).thenReturn(expectedClient);

        // When
        Client result = clientService.readClient(clientId);

        // Then
        assertEquals(expectedClient, result);
        verify(clientDao).readClient(clientId);
    }

    @Test
    public void testCreateClient() {
        // Given
        Client client = new Client();
        client.setCompanyName("Test Company");
        client.setWebsiteUri("https://www.test.com");
        client.setPhoneNumber("555-1234");
        client.setStreetAddress("123 Main St");
        client.setCity("Boston");
        client.setState("MA");
        client.setZipCode("02116");
        
        Integer expectedId = 1;
        when(clientDao.createClient(client)).thenReturn(expectedId);

        // When
        Integer result = clientService.createClient(client);

        // Then
        assertEquals(expectedId, result);
        verify(clientDao).createClient(client);
    }

    @Test
    public void testUpdateClient() {
        // Given
        Client client = new Client();
        client.setClientId(1);
        client.setCompanyName("Updated Company");
        client.setWebsiteUri("https://www.updated.com");
        client.setPhoneNumber("555-5678");
        client.setStreetAddress("456 Oak Ave");
        client.setCity("Cambridge");
        client.setState("MA");
        client.setZipCode("02139");

        // When
        clientService.updateClient(client);

        // Then
        verify(clientDao).updateClient(client);
    }

    @Test
    public void testDeleteClient() {
        // Given
        Integer clientId = 1;

        // When
        clientService.deleteClient(clientId);

        // Then
        verify(clientDao).deleteClient(clientId);
    }

    @Test
    public void testValidateClient_NoErrors() {
        // Given
        Client client = new Client();
        client.setCompanyName("Test Company");
        client.setWebsiteUri("https://www.test.com");
        client.setPhoneNumber("555-1234");
        client.setStreetAddress("123 Main St");
        client.setCity("Boston");
        client.setState("MA");
        client.setZipCode("02116");
        
        when(validator.validate(client)).thenReturn(Collections.emptySet());

        // When
        List<String> result = clientService.validateClient(client);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(validator).validate(client);
    }

    @Test
    public void testValidateClient_WithSingleError() {
        // Given
        Client client = new Client();
        // Missing required fields to trigger validation
        
        ConstraintViolation<Client> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("Company name is required with maximum length of 50");
        
        Set<ConstraintViolation<Client>> violations = new HashSet<>();
        violations.add(violation);
        
        when(validator.validate(client)).thenReturn(violations);

        // When
        List<String> result = clientService.validateClient(client);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Company name is required with maximum length of 50", result.get(0));
        verify(validator).validate(client);
    }

    @Test
    public void testValidateClient_WithMultipleErrors_Sorted() {
        // Given
        Client client = new Client();
        // Missing required fields to trigger validation
        
        ConstraintViolation<Client> violation1 = mock(ConstraintViolation.class);
        when(violation1.getMessage()).thenReturn("Website URI is required with maximum length of 50");
        
        ConstraintViolation<Client> violation2 = mock(ConstraintViolation.class);
        when(violation2.getMessage()).thenReturn("Company name is required with maximum length of 50");
        
        ConstraintViolation<Client> violation3 = mock(ConstraintViolation.class);
        when(violation3.getMessage()).thenReturn("Phone number is required with maximum length of 50");
        
        Set<ConstraintViolation<Client>> violations = new HashSet<>();
        violations.add(violation1);
        violations.add(violation2);
        violations.add(violation3);
        
        when(validator.validate(client)).thenReturn(violations);

        // When
        List<String> result = clientService.validateClient(client);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        // Errors should be sorted alphabetically
        assertEquals("Company name is required with maximum length of 50", result.get(0));
        assertEquals("Phone number is required with maximum length of 50", result.get(1));
        assertEquals("Website URI is required with maximum length of 50", result.get(2));
        verify(validator).validate(client);
    }

    @Test
    public void testGetAssociatedPersons() {
        // Given
        Integer clientId = 1;
        List<Person> expectedPersons = new ArrayList<>();
        Person person = new Person();
        person.setPersonId(1);
        person.setFirstName("John");
        person.setLastName("Doe");
        expectedPersons.add(person);
        
        when(clientDao.getAssociatedPersons(clientId)).thenReturn(expectedPersons);

        // When
        List<Person> result = clientService.getAssociatedPersons(clientId);

        // Then
        assertEquals(expectedPersons, result);
        verify(clientDao).getAssociatedPersons(clientId);
    }
}

