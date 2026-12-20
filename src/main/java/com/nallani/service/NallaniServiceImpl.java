package com.nallani.service;

import com.nallani.model.NallaniEntity;
import com.nallani.repository.NallaniRepository;
import jakarta.inject.Singleton;

import java.util.Optional;

@Singleton
public class NallaniServiceImpl {

    private final NallaniRepository repository;

    public NallaniServiceImpl(NallaniRepository repository) {
        this.repository = repository;
    }

    public Optional<NallaniEntity> find(Long id) {
        return repository.findById(id);
    }
}
