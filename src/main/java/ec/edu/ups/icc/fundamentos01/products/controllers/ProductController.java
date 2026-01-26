package ec.edu.ups.icc.fundamentos01.products.controllers;

import ec.edu.ups.icc.fundamentos01.products.dtos.*;
import ec.edu.ups.icc.fundamentos01.products.services.ProductService;
// 👇 IMPORT NUEVO: Para obtener el usuario del token
import ec.edu.ups.icc.fundamentos01.security.services.UserDetailsImpl;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
// 👇 IMPORT NUEVO: La anotación para inyectar el usuario
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')") 
    public ResponseEntity<List<ProductResponseDto>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<ProductResponseDto>> findAllPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String[] sort) { 
        return ResponseEntity.ok(productService.findAll(page, size, sort));
    }

    @GetMapping("/slice")
    public ResponseEntity<Slice<ProductResponseDto>> findAllSlice(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String[] sort) { 
        return ResponseEntity.ok(productService.findAllSlice(page, size, sort));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponseDto>> findWithFilters(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String[] sort) { 
        return ResponseEntity.ok(productService.findWithFilters(name, minPrice, maxPrice, categoryId, page, size, sort));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ProductResponseDto>> findByUserId(
            @PathVariable Long userId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String[] sort) {
        return ResponseEntity.ok(productService.findByUserIdWithFilters(userId, name, minPrice, maxPrice, categoryId, page, size, sort));
    }

    @GetMapping("/{id}")
    public Object getById(@PathVariable int id) {
        return productService.findOne(id);
    }

    @PostMapping
    public Object create(@Valid @RequestBody CreateProductDto product) {
        return productService.create(product);
    }

    // ============== CAMBIO 1: UPDATE CON VALIDACIÓN DE DUEÑO ==============
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(
            @PathVariable int id, 
            @Valid @RequestBody UpdateProductDto product,
            @AuthenticationPrincipal UserDetailsImpl currentUser) { // 👈 Inyectamos usuario del token
        
        // Pasamos currentUser al servicio para que valide si es el dueño
        return ResponseEntity.ok(productService.update(id, product, currentUser));
    }

    @PatchMapping("/{id}")
    public Object partialUpdate(@PathVariable int id, @RequestBody PartialUpdateProductDto product) {
        return productService.partialUpdate(id, product);
    }

    // ============== CAMBIO 2: DELETE CON VALIDACIÓN DE DUEÑO ==============
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable int id,
            @AuthenticationPrincipal UserDetailsImpl currentUser) { // 👈 Inyectamos usuario del token
        
        // Pasamos currentUser al servicio para validar
        productService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate-name")
    public ResponseEntity validateName(@RequestBody ValidateProductNameDto dto) {
        return ResponseEntity.ok(null);
    }
}