
package com.changeecho.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void testRepositoryCreation() {

        Repository repository = new Repository();

        repository.setRepositoryName("ChangeEcho");
        repository.setOwner("ReethuHV");
        repository.setRepositoryUrl(
            "https://github.com/ReethuHV/ChangeEcho"
        );
        repository.setBranch("main");

        assertEquals("ChangeEcho", repository.getRepositoryName());
        assertEquals("ReethuHV", repository.getOwner());
        assertEquals(
            "https://github.com/ReethuHV/ChangeEcho",
            repository.getRepositoryUrl()
        );
        assertEquals("main", repository.getBranch());
    }
}
