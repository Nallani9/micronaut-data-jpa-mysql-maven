package com.nallani;

import com.nallani.model.NallaniEntity;
import com.nallani.repository.NallaniRepository;
import io.micronaut.context.annotation.Property;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MicronautTest(transactional = false)
@Property(name = "datasources.default.url", value = "jdbc:h2:mem:genres;MODE=MySQL;DB_CLOSE_DELAY=-1")
@Property(name = "datasources.default.driver-class-name", value = "org.h2.Driver")
@Property(name = "datasources.default.dialect", value = "H2")
@Property(name = "datasources.default.username", value = "sa")
@Property(name = "datasources.default.password", value = "")
@Property(name = "jpa.default.properties.hibernate.hbm2ddl.auto", value = "create-drop")
class NallaniControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Inject
    NallaniRepository repository;

    @Test
    void returnsPersistedGenreAsJson() {
        var saved = repository.save(new NallaniEntity(null, "RDU", "Raleigh Durham Airport", "Raleigh"));
        var response = client.toBlocking().exchange(HttpRequest.GET("/genres/" + saved.getId()), NallaniEntity.class);

        assertEquals(HttpStatus.OK, response.status());
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getContentType().orElseThrow());
        var body = response.getBody().orElseThrow();
        assertEquals(saved.getId(), body.getId());
        assertEquals("RDU", body.getCode());
        assertEquals("Raleigh Durham Airport", body.getName());
        assertEquals("Raleigh", body.getCity());
    }

    @Test
    void returnsNotFoundForUnknownId() {
        var error = assertThrows(HttpClientResponseException.class,
                () -> client.toBlocking().exchange("/genres/9000000000"));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void rejectsNonNumericId() {
        var error = assertThrows(HttpClientResponseException.class,
                () -> client.toBlocking().exchange("/genres/abc"));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }
}
