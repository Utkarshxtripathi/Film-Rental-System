package com.filmrental.repository;

import com.filmrental.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Ranjan — saves customer addresses. */
public interface AddressRepository extends JpaRepository<Address, Integer> {}
