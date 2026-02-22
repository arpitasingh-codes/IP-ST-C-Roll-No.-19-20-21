package com.inventory.service;

import com.inventory.dto.StockRequest;
import com.inventory.dto.StockTransactionDTO;
import com.inventory.exception.InvalidStockOperationException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.model.Product;
import com.inventory.model.StockTransaction;
import com.inventory.model.TransactionStatus;
import com.inventory.model.TransactionType;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StockService {

    private final StockTransactionRepository transactionRepository;
    private final ProductRepository productRepository;

    public StockService(StockTransactionRepository transactionRepository, ProductRepository productRepository) {
        this.transactionRepository = transactionRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public StockTransactionDTO addStock(StockRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setTotalStock(product.getTotalStock() + request.getQuantity());
        product.setAvailableStock(product.getAvailableStock() + request.getQuantity());
        productRepository.save(product);

        StockTransaction transaction = createTransaction(product, request.getQuantity(), TransactionType.IN);
        transaction = transactionRepository.save(transaction);

        return mapToDTO(transaction);
    }

    @Transactional
    public StockTransactionDTO removeStock(StockRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getAvailableStock() < request.getQuantity()) {
            throw new InvalidStockOperationException("Insufficient available stock for this operation");
        }

        product.setAvailableStock(product.getAvailableStock() - request.getQuantity());
        product.setTotalStock(product.getTotalStock() - request.getQuantity());

        productRepository.save(product);

        checkLowStockAlert(product);

        StockTransaction transaction = createTransaction(product, request.getQuantity(), TransactionType.OUT);
        transaction = transactionRepository.save(transaction);

        return mapToDTO(transaction);
    }

    public List<StockTransactionDTO> getAllTransactions() {
        return transactionRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public StockTransactionDTO getTransactionById(Long id) {
        StockTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        return mapToDTO(transaction);
    }

    @Transactional
    public StockTransactionDTO cancelTransaction(Long id) {
        StockTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (transaction.getStatus() == TransactionStatus.CANCELLED) {
            throw new InvalidStockOperationException("Transaction is already cancelled");
        }

        Product product = transaction.getProduct();

        // Revert the stock changes
        if (transaction.getTransactionType() == TransactionType.IN) {
            if (product.getAvailableStock() < transaction.getQuantity()) {
                throw new InvalidStockOperationException(
                        "Cannot cancel IN transaction because current stock is lower than transaction quantity");
            }
            product.setAvailableStock(product.getAvailableStock() - transaction.getQuantity());
            product.setTotalStock(product.getTotalStock() - transaction.getQuantity());
        } else {
            product.setAvailableStock(product.getAvailableStock() + transaction.getQuantity());
            product.setTotalStock(product.getTotalStock() + transaction.getQuantity());
        }

        productRepository.save(product);

        transaction.setStatus(TransactionStatus.CANCELLED);
        transactionRepository.save(transaction);

        return mapToDTO(transaction);
    }

    private StockTransaction createTransaction(Product product, Integer quantity, TransactionType type) {
        StockTransaction transaction = new StockTransaction();
        // Generate a 10 character reference code
        transaction.setReferenceCode(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        transaction.setProduct(product);
        transaction.setQuantity(quantity);
        transaction.setTransactionType(type);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.COMPLETED);
        return transaction;
    }

    private void checkLowStockAlert(Product product) {
        // Output an alert to the system log if threshold reached
        if (product.getAvailableStock() <= product.getLowStockThreshold()) {
            System.err.println("ALERT: Product [" + product.getProductCode() + "] " + product.getName()
                    + " has reached low stock ! Current stock: " + product.getAvailableStock());
        }
    }

    private StockTransactionDTO mapToDTO(StockTransaction tx) {
        StockTransactionDTO dto = new StockTransactionDTO();
        dto.setId(tx.getId());
        dto.setReferenceCode(tx.getReferenceCode());
        dto.setProductId(tx.getProduct().getId());
        dto.setProductName(tx.getProduct().getName());
        dto.setQuantity(tx.getQuantity());
        dto.setTransactionType(tx.getTransactionType());
        dto.setTransactionDate(tx.getTransactionDate());
        dto.setStatus(tx.getStatus());
        return dto;
    }
}
