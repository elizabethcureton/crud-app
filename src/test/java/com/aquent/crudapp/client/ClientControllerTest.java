package com.aquent.crudapp.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.aquent.crudapp.person.Person;
import com.aquent.crudapp.person.PersonService;

/**
 * Unit tests for {@link ClientController}.
 */
@RunWith(MockitoJUnitRunner.class)
public class ClientControllerTest {

    @Mock
    private ClientService clientService;

    @Mock
    private RedirectAttributes redirectAttributes;

    @Mock
    private PersonService personService;

    private ClientController clientController;

    @Before
    public void setUp() {
        clientController = new ClientController(clientService, personService);
    }

    @Test
    public void testCreate_ValidClient_RedirectsToList() {
        // Given
        Client client = new Client();
        client.setCompanyName("Test Company");
        client.setWebsiteUri("https://www.test.com");
        client.setPhoneNumber("555-1234");
        client.setStreetAddress("123 Main St");
        client.setCity("Boston");
        client.setState("MA");
        client.setZipCode("02116");
        
        when(clientService.validateClient(client)).thenReturn(Collections.emptyList());
        when(clientService.createClient(client)).thenReturn(1);

        // When
        ModelAndView result = clientController.create(client);

        // Then
        assertNotNull(result);
        assertEquals("redirect:/client/list", result.getViewName());
        verify(clientService).validateClient(client);
        verify(clientService).createClient(client);
    }

    @Test
    public void testCreate_InvalidClient_ReturnsCreateViewWithErrors() {
        // Given
        Client client = new Client();
        client.setCompanyName(""); // Invalid: empty company name
        
        List<String> errors = new ArrayList<>();
        errors.add("Company name is required with maximum length of 50");
        errors.add("Website URI is required with maximum length of 50");
        
        when(clientService.validateClient(client)).thenReturn(errors);

        // When
        ModelAndView result = clientController.create(client);

        // Then
        assertNotNull(result);
        assertEquals("client/create", result.getViewName());
        assertEquals(client, result.getModel().get("client"));
        assertEquals(errors, result.getModel().get("errors"));
        verify(clientService).validateClient(client);
        verify(clientService, never()).createClient(client);
    }

    @Test
    public void testEdit_ValidClient_RedirectsToList() {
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
        
        when(clientService.validateClient(client)).thenReturn(Collections.emptyList());

        // When
        ModelAndView result = clientController.edit(client);

        // Then
        assertNotNull(result);
        assertEquals("redirect:/client/list", result.getViewName());
        verify(clientService).validateClient(client);
        verify(clientService).updateClient(client);
    }

    @Test
    public void testEdit_InvalidClient_ReturnsEditViewWithErrors() {
        // Given
        Client client = new Client();
        client.setClientId(1);
        client.setCompanyName(""); // Invalid: empty company name
        
        List<String> errors = new ArrayList<>();
        errors.add("Company name is required with maximum length of 50");
        
        List<Person> associatedPersons = new ArrayList<>();
        when(clientService.validateClient(client)).thenReturn(errors);
        when(clientService.getAssociatedPersons(client.getClientId())).thenReturn(associatedPersons);

        // When
        ModelAndView result = clientController.edit(client);

        // Then
        assertNotNull(result);
        assertEquals("client/edit", result.getViewName());
        assertEquals(client, result.getModel().get("client"));
        assertEquals(errors, result.getModel().get("errors"));
        assertEquals(associatedPersons, result.getModel().get("associatedPersons"));
        verify(clientService).validateClient(client);
        verify(clientService, never()).updateClient(client);
        verify(clientService).getAssociatedPersons(client.getClientId());
    }

    @Test
    public void testDelete_WithDeleteCommand_CallsServiceDelete() {
        // Given
        Integer clientId = 1;
        String command = ClientController.COMMAND_DELETE;

        // When
        String result = clientController.delete(command, clientId, redirectAttributes);

        // Then
        assertEquals("redirect:/client/list", result);
        verify(clientService).deleteClient(clientId);
    }

    @Test
    public void testDelete_WithCancelCommand_DoesNotCallServiceDelete() {
        // Given
        Integer clientId = 1;
        String command = "Cancel";

        // When
        String result = clientController.delete(command, clientId, redirectAttributes);

        // Then
        assertEquals("redirect:/client/list", result);
        verify(clientService, never()).deleteClient(clientId);
    }

    @Test
    public void testDelete_WithOtherCommand_DoesNotCallServiceDelete() {
        // Given
        Integer clientId = 1;
        String command = "Other";

        // When
        String result = clientController.delete(command, clientId, redirectAttributes);

        // Then
        assertEquals("redirect:/client/list", result);
        verify(clientService, never()).deleteClient(clientId);
    }
}