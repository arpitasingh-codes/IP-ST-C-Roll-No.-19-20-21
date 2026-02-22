package com.inventory.service;

import com.inventory.dto.ProductDTO;
import com.inventory.exception.InvalidStockOperationException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.model.Product;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductDTO addProduct(ProductDTO dto) {
        Product product = mapToEntity(dto);
        // initial stock setup
        if (product.getTotalStock() == null)
            product.setTotalStock(0);
        if (product.getAvailableStock() == null)
            product.setAvailableStock(product.getTotalStock());

        Product savedProduct = productRepository.save(product);
        return mapToDTO(savedProduct);
    }

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return mapToDTO(product);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        product.setProductCode(dto.getProductCode());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setLowStockThreshold(dto.getLowStockThreshold());
        // do not update stock directly here, stock is managed via StockService

        Product updatedProduct = productRepository.save(product);
        return mapToDTO(updatedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (product.getAvailableStock() > 0) {
            throw new InvalidStockOperationException("Cannot delete product with active stock.");
        }

        productRepository.delete(product);
    }

    public List<ProductDTO> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<ProductDTO> searchProductsByPriceRange(Double min, Double max) {
        return productRepository.findByPriceBetween(min, max).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<ProductDTO> getLowStockProducts() {
        return productRepository.findProductsWithLowStock().stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    private Product mapToEntity(ProductDTO dto) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setProductCode(dto.getProductCode());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setTotalStock(dto.getTotalStock());
        product.setAvailableStock(dto.getAvailableStock());
        product.setLowStockThreshold(dto.getLowStockThreshold());
        return product;
    }

    private ProductDTO mapToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setProductCode(product.getProductCode());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setTotalStock(product.getTotalStock());
        dto.setAvailableStock(product.getAvailableStock());
        dto.setLowStockThreshold(product.getLowStockThreshold());
        return dto;
    }
}
