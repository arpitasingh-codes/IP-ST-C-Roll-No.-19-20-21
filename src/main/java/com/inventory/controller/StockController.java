package com.inventory.controller;

import com.inventory.dto.StockRequest;
import com.inventory.dto.StockTransactionDTO;
import com.inventory.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/in")
    public ResponseEntity<StockTransactionDTO> addStock(@Valid @RequestBody StockRequest request) {
        StockTransactionDTO transaction = stockService.addStock(request);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }

    @PostMapping("/out")
    public ResponseEntity<StockTransactionDTO> removeStock(@Valid @RequestBody StockRequest request) {
        StockTransactionDTO transaction = stockService.removeStock(request);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<StockTransactionDTO>> getAllTransactions() {
        return ResponseEntity.ok(stockService.getAllTransactions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockTransactionDTO> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.getTransactionById(id));
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<StockTransactionDTO> cancelTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.cancelTransaction(id));
    }
}
