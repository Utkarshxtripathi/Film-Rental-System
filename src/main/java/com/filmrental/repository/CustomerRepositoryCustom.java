package com.filmrental.repository;

import java.util.List;
import java.util.Optional;

/** Owner: Ranjan — named customer data operations used by CustomerService. */
public interface CustomerRepositoryCustom {
    List<Object[]> findCustomerSummaries(String search, int limit, int offset);
    long countCustomerSummaries(String search);
    List<Object[]> findCustomerSummaryById(Integer id);
    List<Object[]> findRentalsByCustomerId(Integer customerId);
    List<Object[]> findPaymentsByCustomerId(Integer customerId);
    Optional<Integer> findCountryIdByName(String country);
    void insertCountry(String country);
    Optional<Integer> findCityIdByNameAndCountry(String city, Integer countryId);
    void insertCity(String city, Integer countryId);
    void insertAddress(String address, Integer cityId);
    Integer getLastInsertId();
}
