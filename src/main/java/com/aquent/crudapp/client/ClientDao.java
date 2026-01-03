package com.aquent.crudapp.client;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.aquent.crudapp.person.Person;

/**
 * Operations on the "client" table.
 */
@Repository
public interface ClientDao {

    /**
     * Retrieves all of the client records.
     *
     * @return list of client records
     */
    List<Client> listClients();

    /**
     * Creates a new client record.
     *
     * @param client the values to save
     * @return the new client ID
     */
    Integer createClient(Client client);

    /**
     * Retrieves a client record by ID.
     *
     * @param id the client ID
     * @return the client record
     */
    Client readClient(Integer id);

    /**
     * Updates an existing client record.
     *
     * @param client the new values to save
     */
    void updateClient(Client client);

    /**
     * Deletes a client record by ID.
     *
     * @param id the client ID
     */
    void deleteClient(Integer id);

    /**
     * Retrieves all persons associated with a client.
     *
     * @param clientId the client ID
     * @return list of person records associated with the client
     */
    List<Person> getAssociatedPersons(Integer clientId);
}