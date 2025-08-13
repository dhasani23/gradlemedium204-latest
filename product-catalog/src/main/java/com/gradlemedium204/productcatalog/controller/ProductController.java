package com.gradlemedium204.productcatalog.controller;

import com.gradlemedium204.common.dto.ResponseDto;
import com.gradlemedium204.productcatalog.dto.ProductDto;
import com.gradlemedium204.productcatalog.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for product management endpoints.
 * Provides APIs for creating, updating, retrieving, and deleting products.
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    
    private final ProductService productService;
    
    /**
     * Constructor injection of the product service dependency.
     *
     * @param productService Service for handling product business logic
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    /**
     * Create new product endpoint.
     * Creates a new product with the provided details.
     *
     * @param productDto Product data to create
     * @return ResponseEntity containing the created product and HTTP status
     */
    @PostMapping
    public ResponseEntity<ResponseDto<ProductDto>> createProduct(@RequestBody ProductDto productDto) {
        try {
            logger.info("Received request to create new product: {}", productDto.getSku());
            
            ProductDto createdProduct = productService.createProduct(productDto);
            
            ResponseDto<ProductDto> responseDto = ResponseDto.success(
                createdProduct, 
                "Product created successfully", 
                HttpStatus.CREATED.value()
            );
            
            logger.info("Product created successfully with ID: {}", createdProduct.getId());
            return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to create product: {}", e.getMessage());
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                e.getMessage(),
                "PRODUCT_CREATION_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Unexpected error while creating product", e);
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update product endpoint.
     * Updates an existing product with the provided details.
     *
     * @param id Product ID to update
     * @param productDto Updated product data
     * @return ResponseEntity containing the updated product and HTTP status
     */
    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto<ProductDto>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDto productDto) {
        try {
            logger.info("Received request to update product ID: {}", id);
            
            ProductDto updatedProduct = productService.updateProduct(id, productDto);
            
            ResponseDto<ProductDto> responseDto = ResponseDto.success(
                updatedProduct, 
                "Product updated successfully", 
                HttpStatus.OK.value()
            );
            
            logger.info("Product updated successfully: {}", id);
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to update product: {}", e.getMessage());
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                e.getMessage(),
                "PRODUCT_UPDATE_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Unexpected error while updating product", e);
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get product by ID endpoint.
     * Retrieves a product by its unique identifier.
     *
     * @param id Product ID to retrieve
     * @return ResponseEntity containing the product and HTTP status
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResponseDto<ProductDto>> getProduct(@PathVariable Long id) {
        try {
            logger.info("Received request to get product ID: {}", id);
            
            ProductDto product = productService.getProductById(id);
            
            ResponseDto<ProductDto> responseDto = ResponseDto.success(
                product, 
                "Product retrieved successfully", 
                HttpStatus.OK.value()
            );
            
            logger.debug("Product retrieved successfully: {}", id);
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to retrieve product: {}", e.getMessage());
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                e.getMessage(),
                "PRODUCT_NOT_FOUND",
                HttpStatus.NOT_FOUND.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error while retrieving product", e);
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all products endpoint.
     * Retrieves all available products.
     *
     * @return ResponseEntity containing a list of products and HTTP status
     */
    @GetMapping
    public ResponseEntity<ResponseDto<List<ProductDto>>> getAllProducts() {
        try {
            logger.info("Received request to get all products");
            
            List<ProductDto> products = productService.getAllProducts();
            
            ResponseDto<List<ProductDto>> responseDto = ResponseDto.success(
                products, 
                "Products retrieved successfully", 
                HttpStatus.OK.value()
            );
            
            logger.debug("Retrieved {} products successfully", products.size());
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Unexpected error while retrieving all products", e);
            ResponseDto<List<ProductDto>> errorResponse = ResponseDto.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Delete product endpoint.
     * Removes a product from the system by its ID.
     *
     * @param id Product ID to delete
     * @return ResponseEntity with operation result and HTTP status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDto<Void>> deleteProduct(@PathVariable Long id) {
        try {
            logger.info("Received request to delete product ID: {}", id);
            
            productService.deleteProduct(id);
            
            ResponseDto<Void> responseDto = ResponseDto.success(
                null, 
                "Product deleted successfully", 
                HttpStatus.NO_CONTENT.value()
            );
            
            logger.info("Product deleted successfully: {}", id);
            return new ResponseEntity<>(responseDto, HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to delete product: {}", e.getMessage());
            ResponseDto<Void> errorResponse = ResponseDto.error(
                e.getMessage(),
                "PRODUCT_NOT_FOUND",
                HttpStatus.NOT_FOUND.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error while deleting product", e);
            ResponseDto<Void> errorResponse = ResponseDto.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get product by SKU endpoint.
     * Retrieves a product by its unique SKU (Stock Keeping Unit).
     *
     * @param sku Product SKU to retrieve
     * @return ResponseEntity containing the product and HTTP status
     */
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ResponseDto<ProductDto>> getProductBySku(@PathVariable String sku) {
        try {
            logger.info("Received request to get product by SKU: {}", sku);
            
            ProductDto product = productService.getProductsBySku(sku);
            
            ResponseDto<ProductDto> responseDto = ResponseDto.success(
                product, 
                "Product retrieved successfully", 
                HttpStatus.OK.value()
            );
            
            logger.debug("Product retrieved successfully by SKU: {}", sku);
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to retrieve product by SKU: {}", e.getMessage());
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                e.getMessage(),
                "PRODUCT_NOT_FOUND",
                HttpStatus.NOT_FOUND.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error while retrieving product by SKU", e);
            ResponseDto<ProductDto> errorResponse = ResponseDto.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // TODO: Add endpoint for searching products by multiple criteria (category, price range, etc.)
    
    // TODO: Add endpoint for bulk product operations (create/update multiple products at once)
    
    // FIXME: Implement pagination for getAllProducts to handle large product catalogs
    
    // FIXME: Implement proper validation for product data in create and update endpoints
}