package com.filmrental.service;

import com.filmrental.dto.CustomerDtos.CustomerDetailResponse;
import com.filmrental.dto.CustomerDtos.CustomerPageResponse;
import com.filmrental.dto.CustomerDtos.CustomerRequest;
import com.filmrental.dto.CustomerDtos.CustomerSummary;
import com.filmrental.dto.CustomerDtos.PaymentHistoryItem;
import com.filmrental.dto.CustomerDtos.RentalHistoryItem;
import com.filmrental.entity.Address;
import com.filmrental.entity.City;
import com.filmrental.entity.Country;
import com.filmrental.entity.Customer;
import com.filmrental.repository.AddressRepository;
import com.filmrental.repository.CityRepository;
import com.filmrental.repository.CountryRepository;
import com.filmrental.repository.CustomerRepository;
import com.filmrental.repository.PaymentRepository;
import com.filmrental.repository.RentalRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Owner: Ranjan — manages customers and their rental and payment history. */
@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository customers;
    private final RentalRepository rentals;
    private final PaymentRepository payments;
    private final AddressRepository addresses;
    private final CityRepository cities;
    private final CountryRepository countries;

    public CustomerService(CustomerRepository customers, RentalRepository rentals, PaymentRepository payments,
                           AddressRepository addresses, CityRepository cities, CountryRepository countries) {
        this.customers = customers;
        this.rentals = rentals;
        this.payments = payments;
        this.addresses = addresses;
        this.cities = cities;
        this.countries = countries;
    }

    public CustomerPageResponse getAllCustomers(String search, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = size < 1 || size > 100 ? 10 : size;
        if ((long) safePage * safeSize > Integer.MAX_VALUE) throw new IllegalArgumentException("Page is too large.");
        var request = PageRequest.of(safePage, safeSize, Sort.by("customerId"));
        String term = search == null ? "" : search;
        var result = customers
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrAddress_City_CityContainingIgnoreCase(
                        term, term, term, term, request);
        return new CustomerPageResponse(result.map(CustomerService::summary).getContent(), safePage, safeSize,
                result.getTotalElements(), result.getTotalPages());
    }

    public CustomerSummary getCustomerById(Integer id) {
        return summary(requireCustomer(id));
    }

    public List<RentalHistoryItem> getCustomerRentals(Integer id) {
        requireCustomer(id);
        return rentalHistory(id);
    }

    public List<PaymentHistoryItem> getCustomerPayments(Integer id) {
        requireCustomer(id);
        return paymentHistory(id);
    }

    public CustomerDetailResponse getCustomerDetails(Integer id) {
        return new CustomerDetailResponse(getCustomerById(id), rentalHistory(id), paymentHistory(id));
    }

    @Transactional
    public CustomerSummary createCustomer(CustomerRequest req) {
        if (isBlank(req.firstName()) || isBlank(req.lastName())) {
            throw new IllegalArgumentException("First name and last name are required.");
        }

        Customer customer = new Customer();
        applyChanges(customer, req);
        if (customer.getAddress() == null) customer.setAddress(addresses.getReferenceById(1));
        return summary(customers.save(customer));
    }

    @Transactional
    public CustomerSummary updateCustomer(Integer id, CustomerRequest req) {
        Customer customer = requireCustomer(id);
        applyChanges(customer, req);
        return summary(customer);
    }

    @Transactional
    public CustomerSummary deactivateCustomer(Integer id) {
        Customer customer = requireCustomer(id);
        customer.setActive(false);
        return summary(customer);
    }

    @Transactional
    public String deleteOrArchiveCustomer(Integer id) {
        Customer customer = customers.findByCustomerId(id).orElseThrow(() -> missing(id));
        if (rentals.existsByCustomer_CustomerId(id) || payments.existsByCustomerId(id)) {
            customer.setActive(false);
            return "Customer " + id + " has rental/payment history, so account was archived (active=false).";
        }
        customers.delete(customer);
        return "Customer " + id + " permanently deleted.";
    }

    private void applyChanges(Customer customer, CustomerRequest req) {
        if (!isBlank(req.firstName())) customer.setFirstName(req.firstName().trim());
        if (!isBlank(req.lastName())) customer.setLastName(req.lastName().trim());
        if (req.email() != null) customer.setEmail(req.email().isBlank() ? null : req.email().trim());
        if (req.active() != null) customer.setActive(req.active());
        if (req.storeId() != null) customer.setStoreId(req.storeId());
        if (!isBlank(req.address()) || !isBlank(req.city()) || !isBlank(req.country())) {
            customer.setAddress(saveAddress(req));
        }
    }

    private Address saveAddress(CustomerRequest req) {
        String countryName = isBlank(req.country()) ? "India" : req.country().trim();
        String cityName = isBlank(req.city()) ? "Mumbai" : req.city().trim();
        String street = isBlank(req.address()) ? "100 Main Street" : req.address().trim();
        Country country = countries.findFirstByNameIgnoreCaseOrderByIdAsc(countryName)
                .orElseGet(() -> countries.save(new Country(countryName)));
        City city = cities.findFirstByCityIgnoreCaseAndCountry_IdOrderByIdAsc(cityName, country.getId())
                .orElseGet(() -> cities.save(new City(cityName, country)));
        return addresses.save(new Address(street, city));
    }

    private List<RentalHistoryItem> rentalHistory(Integer id) {
        return rentals.findByCustomer_CustomerIdOrderByRentalDateDescIdDesc(id).stream()
                .map(rental -> new RentalHistoryItem(rental.getId(), rental.getInventory().getId(),
                        rental.getInventory().getFilm().getTitle(), rental.getRentalDate(), rental.getReturnDate()))
                .toList();
    }

    private List<PaymentHistoryItem> paymentHistory(Integer id) {
        return payments.findByCustomerIdOrderByPaymentDateDescIdDesc(id).stream()
                .map(payment -> new PaymentHistoryItem(payment.getId(), payment.getRentalId(),
                        payment.getAmount(), payment.getPaymentDate()))
                .toList();
    }

    private Customer requireCustomer(Integer id) {
        return customers.findById(id).orElseThrow(() -> missing(id));
    }

    private static NoSuchElementException missing(Integer id) {
        return new NoSuchElementException("Customer not found with id: " + id);
    }

    private static CustomerSummary summary(Customer customer) {
        var address = customer.getAddress();
        var city = address.getCity();
        return new CustomerSummary(customer.getCustomerId(), customer.getStoreId(),
                customer.getFirstName(), customer.getLastName(), customer.getEmail(), address.getAddress(),
                city.getCity(), city.getCountry().getName(), customer.getActive(), customer.getCreateDate());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
