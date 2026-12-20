package com.nallani.resources;

import com.nallani.model.NallaniEntity;
import com.nallani.service.NallaniServiceImpl;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

@ExecuteOn(TaskExecutors.BLOCKING)
@Controller("/genres")
public class NallaniController {

    private final NallaniServiceImpl service;

    public NallaniController(NallaniServiceImpl service) {
        this.service = service;
    }

    @Get("/{id}")
    public HttpResponse<NallaniEntity> show(@PathVariable Long id) {
        return service.find(id)
                .map(HttpResponse::ok)
                .orElseGet(HttpResponse::notFound);
    }
}
