package com.filmrental.repository;

import com.filmrental.entity.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Janhavi — accesses Sakila actors. */
public interface ActorRepository extends JpaRepository<Actor, Integer> {}
