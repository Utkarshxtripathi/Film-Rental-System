package com.filmrental.service;

import com.filmrental.dto.Dtos;
import com.filmrental.entity.Customer;
import com.filmrental.entity.Film;
import com.filmrental.entity.Inventory;
import com.filmrental.entity.Store;
import com.filmrental.repository.CustomerRepository;
import com.filmrental.repository.InventoryRepository;
import com.filmrental.repository.RentalRepository;
import com.filmrental.repository.StoreRepository;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner: Vishwanath — reads stores, stock, customers and recent rentals. */
@Service
@Transactional(readOnly = true)
public class StoreService {
    private final StoreRepository stores;
    private final InventoryRepository stock;
    private final CustomerRepository customers;
    private final RentalRepository rentals;

    public StoreService(StoreRepository stores, InventoryRepository stock,
                        CustomerRepository customers, RentalRepository rentals) {
        this.stores = stores;
        this.stock = stock;
        this.customers = customers;
        this.rentals = rentals;
    }

    public Dtos.Page<Dtos.Store> list(String search, int page, int size) {
        String term = Pages.searchTerm(search);
        var matches = stores.findAll(Sort.by("id")).stream()
                .filter(store -> Pages.matches(store.getManager().getName() + " " + store.getAddress().getCity().getCity(), term))
                .toList();
        return Pages.of(matches, page, size, this::summary);
    }

    public Dtos.Store find(Integer id) {
        return summary(requireStore(id));
    }

    public Dtos.Store summary(Integer id) {
        return find(id);
    }

    public List<Dtos.StoreInventory> inventory(Integer id) {
        requireStore(id);
        var checkedOut = rentals.findByInventory_Store_IdAndReturnDateIsNull(id).stream()
                .map(rental -> rental.getInventory().getId()).collect(Collectors.toSet());
        var copiesByFilm = stock.findByStore_Id(id).stream().collect(Collectors.groupingBy(Inventory::getFilm));
        return copiesByFilm.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Film::getTitle).thenComparing(Film::getId)))
                .map(entry -> new Dtos.StoreInventory(entry.getKey().getTitle(), entry.getValue().size(),
                        entry.getValue().stream().filter(copy -> !checkedOut.contains(copy.getId())).count()))
                .toList();
    }

    public List<Dtos.StoreCustomer> customers(Integer id) {
        requireStore(id);
        return customers.findByStoreIdOrderByLastNameAscFirstNameAsc(id).stream()
                .map(customer -> new Dtos.StoreCustomer(
                        customer.getCustomerId(), name(customer), customer.getEmail(), customer.getActive()))
                .toList();
    }

    public List<Dtos.StoreRental> rentals(Integer id) {
        requireStore(id);
        return rentals.findTop20ByInventory_Store_IdOrderByRentalDateDescIdDesc(id).stream()
                .map(rental -> new Dtos.StoreRental(rental.getId(), name(rental.getCustomer()),
                        rental.getInventory().getFilm().getTitle(), date(rental.getRentalDate()), date(rental.getReturnDate())))
                .toList();
    }

    private Store requireStore(Integer id) {
        return stores.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Store " + id + " not found"));
    }

    private Dtos.Store summary(Store store) {
        var address = store.getAddress();
        var city = address.getCity();
        var id = store.getId();
        return new Dtos.Store(id, store.getManager().getName(), address.getAddress(), city.getCity(),
                city.getCountry().getName(), stock.countByStore_Id(id), customers.countByStoreId(id),
                rentals.countByInventory_Store_Id(id));
    }

    private static String name(Customer customer) {
        return customer.getFirstName() + " " + customer.getLastName();
    }

    private static String date(LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value).toString();
    }
}
