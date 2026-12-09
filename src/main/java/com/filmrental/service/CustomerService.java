package com.filmrental.service;

import com.filmrental.config.RecordKeys;
import static com.filmrental.config.RecordKeys.Kind.CUSTOMER;
import static com.filmrental.config.RecordKeys.Kind.STORE;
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
import com.filmrental.repository.StoreRepository;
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
    private final StoreRepository stores;
    private final RecordKeys keys;

    public CustomerService(CustomerRepository customers, RentalRepository rentals, PaymentRepository payments,
                           AddressRepository addresses, CityRepository cities, CountryRepository countries,
                           StoreRepository stores, RecordKeys keys) {
        this.customers = customers;
        this.rentals = rentals;
        this.payments = payments;
        this.addresses = addresses;
        this.cities = cities;
        this.countries = countries;
        this.stores = stores;
        this.keys = keys;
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
        return new CustomerPageResponse(result.map(this::summary).getContent(), safePage, safeSize,
                result.getTotalElements(), result.getTotalPages());
    }

    public CustomerSummary getCustomer(String key) {
        return summary(requireCustomer(key));
    }

    public List<RentalHistoryItem> getCustomerRentals(String key) {
        return rentalHistory(requireCustomer(key).getCustomerId());
    }

    public List<PaymentHistoryItem> getCustomerPayments(String key) {
        return paymentHistory(requireCustomer(key).getCustomerId());
    }

    public CustomerDetailResponse getCustomerDetails(String key) {
        Customer customer = requireCustomer(key);
        Integer id = customer.getCustomerId();
        return new CustomerDetailResponse(summary(customer), rentalHistory(id), paymentHistory(id));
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
    public CustomerSummary updateCustomer(String key, CustomerRequest req) {
        Customer customer = requireCustomer(key);
        applyChanges(customer, req);
        return summary(customer);
    }

    @Transactional
    public CustomerSummary deactivateCustomer(String key) {
        Customer customer = requireCustomer(key);
        customer.setActive(false);
        return summary(customer);
    }

    @Transactional
    public String deleteOrArchiveCustomer(String key) {
        int id = keys.decode(CUSTOMER, key);
        Customer customer = customers.findByCustomerId(id).orElseThrow(CustomerService::missing);
        if (rentals.existsByCustomer_CustomerId(id) || payments.existsByCustomerId(id)) {
            customer.setActive(false);
            return "Customer archived. Rental and payment history was kept.";
        }
        customers.delete(customer);
        return "Customer permanently deleted.";
    }

    private void applyChanges(Customer customer, CustomerRequest req) {
        if (!isBlank(req.firstName())) customer.setFirstName(req.firstName().trim());
        if (!isBlank(req.lastName())) customer.setLastName(req.lastName().trim());
        if (req.email() != null) customer.setEmail(req.email().isBlank() ? null : req.email().trim());
        if (req.active() != null) customer.setActive(req.active());
        if (!isBlank(req.storeKey())) {
            int storeId = keys.decode(STORE, req.storeKey());
            if (!stores.existsById(storeId)) throw new IllegalArgumentException("Select an existing store.");
            customer.setStoreId(storeId);
        }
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
                .map(rental -> new RentalHistoryItem(rental.getInventory().getFilm().getTitle(),
                        rental.getRentalDate(), rental.getReturnDate()))
                .toList();
    }

    private List<PaymentHistoryItem> paymentHistory(Integer id) {
        return payments.findByCustomerIdOrderByPaymentDateDescIdDesc(id).stream()
                .map(payment -> {
                    var rental = payment.getRental();
                    String title = rental == null ? null : rental.getInventory().getFilm().getTitle();
                    return new PaymentHistoryItem(title, payment.getAmount(), payment.getPaymentDate());
                })
                .toList();
    }

    private Customer requireCustomer(String key) {
        return customers.findById(keys.decode(CUSTOMER, key)).orElseThrow(CustomerService::missing);
    }

    private static NoSuchElementException missing() {
        return new NoSuchElementException("Customer not found.");
    }

    private CustomerSummary summary(Customer customer) {
        var address = customer.getAddress();
        var city = address.getCity();
        var storeCity = stores.getReferenceById(customer.getStoreId()).getAddress().getCity();
        return new CustomerSummary(keys.encode(CUSTOMER, customer.getCustomerId()),
                keys.encode(STORE, customer.getStoreId()), storeCity.getCity() + ", " + storeCity.getCountry().getName(),
                customer.getFirstName(), customer.getLastName(), customer.getEmail(), address.getAddress(),
                city.getCity(), city.getCountry().getName(), customer.getActive(), customer.getCreateDate());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
