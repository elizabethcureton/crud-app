package com.aquent.crudapp.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.aquent.crudapp.person.PersonService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.aquent.crudapp.person.Person;

/**
 * Controller for handling basic client management operations.
 */
@Controller
@RequestMapping("client")
public class ClientController {

    public static final String COMMAND_DELETE = "Delete";

    private final ClientService clientService;
    private final PersonService personService;

    public ClientController(ClientService clientService, PersonService personService) {
        this.clientService = clientService;
        this.personService = personService;
    }

    /**
     * Renders the listing page.
     *
     * @return list view populated with the current list of clients
     */
    @GetMapping(value = "list")
    public ModelAndView list() {
        List<Client> clients = clientService.listClients();
        java.util.Map<Integer, Integer> contactCounts = new java.util.HashMap<>();
        for (Client client : clients) {
            contactCounts.put(client.getClientId(), clientService.getAssociatedPersons(client.getClientId()).size());
        }
        ModelAndView mav = new ModelAndView("client/list");
        mav.addObject("clients", clients);
        mav.addObject("contactCounts", contactCounts);
        return mav;
    }

    /**
     * Renders an empty form used to create a new client record.
     *
     * @return create view populated with an empty client
     */
    @GetMapping(value = "create")
    public ModelAndView create() {
        ModelAndView mav = new ModelAndView("client/create");
        mav.addObject("client", new Client());
        mav.addObject("errors", new ArrayList<String>());
        return mav;
    }

    /**
     * Validates and saves a new client.
     * On success, the user is redirected to the listing page.
     * On failure, the form is redisplayed with the validation errors.
     *
     * @param client populated form bean for the client
     * @return redirect, or create view with errors
     */
    @PostMapping(value = "create")
    public ModelAndView create(Client client) {
        List<String> errors = clientService.validateClient(client);
        if (errors.isEmpty()) {
            clientService.createClient(client);
            return new ModelAndView("redirect:/client/list");
        } else {
            ModelAndView mav = new ModelAndView("client/create");
            mav.addObject("client", client);
            mav.addObject("errors", errors);
            return mav;
        }
    }

    /**
     * Renders an edit form for an existing client record.
     *
     * @param clientId the ID of the client to edit
     * @return edit view populated from the client record
     */
    @GetMapping(value = "edit/{clientId}")
    public ModelAndView edit(@PathVariable Integer clientId) {
        ModelAndView mav = new ModelAndView("client/edit");
        mav.addObject("client", clientService.readClient(clientId));
        mav.addObject("associatedPersons", clientService.getAssociatedPersons(clientId));
        mav.addObject("allPersons", personService.listPeople());
        mav.addObject("errors", new ArrayList<String>());
        return mav;
    }

    /**
     * Validates and saves an edited client.
     * On success, the user is redirected to the listing page.
     * On failure, the form is redisplayed with the validation errors.
     *
     * @param client populated form bean for the client
     * @return redirect, or edit view with errors
     */
    @PostMapping(value = "edit")
    public ModelAndView edit(Client client) {
        List<String> errors = clientService.validateClient(client);
        if (errors.isEmpty()) {
            clientService.updateClient(client);
            return new ModelAndView("redirect:/client/list");
        } else {
            ModelAndView mav = new ModelAndView("client/edit");
            mav.addObject("client", client);
            mav.addObject("associatedPersons", clientService.getAssociatedPersons(client.getClientId()));
            mav.addObject("allPersons", personService.listPeople());
            mav.addObject("errors", errors);
            return mav;
        }
    }

    /**
     * Adds a contact to a client by setting the person's client_id.
     *
     * @param clientId the ID of the client
     * @param personId the ID of the person to add (if null, redirect to the client list page)
     * @return redirect to the client edit page
     */
    @GetMapping(value = "edit/{clientId}/add-contact")
    public String addContact(@PathVariable Integer clientId, @RequestParam(required = false) Integer personId) {
        if (personId == null) {
            return "redirect:/client/list";
        }
        Person person = personService.readPerson(personId);
        person.setClientId(clientId);
        personService.updatePerson(person);
        return "redirect:/client/edit/" + clientId;
    }

    /**
     * Removes a contact from a client by setting the person's client_id to null.
     *
     * @param clientId the ID of the client
     * @param personId the ID of the person to remove
     * @return redirect to the client edit page
     */
    @GetMapping(value = "edit/{clientId}/remove-contact/{personId}")
    public String removeContact(@PathVariable Integer clientId, @PathVariable Integer personId) {
        Person person = personService.readPerson(personId);
        person.setClientId(null);
        personService.updatePerson(person);
        return "redirect:/client/edit/" + clientId;
    }

    /**
     * Renders the deletion confirmation page.
     *
     * @param clientId the ID of the client to be deleted
     * @return delete view populated from the client record
     */
    @GetMapping(value = "delete/{clientId}")
    public ModelAndView delete(@PathVariable Integer clientId) {
        ModelAndView mav = new ModelAndView("client/delete");
        mav.addObject("client", clientService.readClient(clientId));
        return mav;
    }

    /**
     * Handles client deletion or cancellation, redirecting to the listing page in either case.
     *
     * @param command the command field from the form
     * @param clientId the ID of the client to be deleted
     * @return redirect to the listing page
     */
    @PostMapping(value = "delete")
    public String delete(@RequestParam String command, @RequestParam Integer clientId, RedirectAttributes redirectAttributes) {
        if (COMMAND_DELETE.equals(command)) {
            try {
                clientService.deleteClient(clientId);
            } catch (DataIntegrityViolationException e) {
                redirectAttributes.addFlashAttribute("error", 
                    "Cannot delete client. Please remove all associated contacts first.");
            }
        }
        return "redirect:/client/list";
    }
}