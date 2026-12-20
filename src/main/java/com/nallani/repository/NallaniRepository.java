package com.nallani.repository;

import com.nallani.model.NallaniEntity;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface NallaniRepository extends JpaRepository<NallaniEntity, Long> {
}
