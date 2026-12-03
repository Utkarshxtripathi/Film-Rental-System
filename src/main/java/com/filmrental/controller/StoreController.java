
package com.filmrental.controller;

import com.filmrental.repository.StoreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StoreController {

    private final StoreRepository storeRepository;

    public StoreController(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @GetMapping("/stores")
    public String showStores(Model model) {

        model.addAttribute("stores", storeRepository.findAll());

        return "store/store-list";
    }
}
