package com.vehiclerental.controller;

import com.vehiclerental.entity.Offer;
import com.vehiclerental.service.OfferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/offers")
public class AdminOfferController {

    private final OfferService offerService;

    public AdminOfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    public ResponseEntity<List<Offer>> list() {
        return ResponseEntity.ok(offerService.getAllOffers());
    }

    @PostMapping
    public ResponseEntity<Offer> create(@RequestBody Offer req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Offer> update(@PathVariable Long id, @RequestBody Offer req) {
        return ResponseEntity.ok(offerService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        offerService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Offer deleted successfully."));
    }
}
