package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Short> {

    /** Ha uma linha so, e o id dela e 1 — garantido pelo check da migracao V17. */
    default Optional<Profile> carregar() {
        return findById((short) 1);
    }
}
