package com.distribuida.rest;

import com.distribuida.dto.CustomersDTO;
import com.distribuida.dto.PurchaseOrderDTO;
import com.distribuida.repo.CustomersRepo;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import jakarta.inject.Inject;

import java.util.List;

@Controller("/customers")
public class CustomerRest {

    @Inject
    private CustomersRepo customersRepo;

    @Get("/")
    public List<CustomersDTO> findAll() {
        return customersRepo.findAll()
                .stream()
                .map(it -> {
                    var purchaseOrders = it.getOrders().stream()
                            .map(it2 -> PurchaseOrderDTO.builder()
                                    .id(it2.getId())
                                    .placed_on(it2.getPlaced_on())
                                    .delivered_on(it2.getDelivered_on())
                                    .total(it2.getTotal())
                                    .status(it2.getStatus())
                                    .build())
                            .toList();
                    return CustomersDTO.builder()
                            .id(it.getId())
                            .name(it.getName())
                            .email(it.getEmail())
                            .purchaseOrders(purchaseOrders)
                            .build();
                }).toList();
    }
}
