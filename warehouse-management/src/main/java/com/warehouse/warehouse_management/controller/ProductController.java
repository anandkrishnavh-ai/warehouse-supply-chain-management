
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Category;
import com.warehouse.warehouse_management.entity.Product;
import com.warehouse.warehouse_management.entity.Supplier;
import com.warehouse.warehouse_management.repository.CategoryRepository;
import com.warehouse.warehouse_management.repository.ProductRepository;
import com.warehouse.warehouse_management.repository.SupplierRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductController(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@RequestBody Product product) {
        product.setProductId(null);
        validateAndSetRelations(product);
        return productRepository.save(product);
    }

    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Integer id,
            @RequestBody Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        existingProduct.setProductName(updatedProduct.getProductName());
        existingProduct.setUnitPrice(updatedProduct.getUnitPrice());
        existingProduct.setReorderLevel(updatedProduct.getReorderLevel());

        validateAndSetRelations(updatedProduct);

        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setSupplier(updatedProduct.getSupplier());

        return productRepository.save(existingProduct);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        productRepository.delete(product);
    }

    private void validateAndSetRelations(Product product) {
        if (product.getCategory() == null
                || product.getCategory().getCategoryId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Category ID is required");
        }

        Integer categoryId = product.getCategory().getCategoryId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid category ID"));

        product.setCategory(category);

        if (product.getSupplier() != null
                && product.getSupplier().getSupplierId() != null) {

            Integer supplierId = product.getSupplier().getSupplierId();

            Supplier supplier = supplierRepository.findById(supplierId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Invalid supplier ID"));

            product.setSupplier(supplier);
        } else {
            product.setSupplier(null);
        }
    }
}
