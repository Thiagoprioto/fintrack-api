package com.thiago.fintrack.controller.category;

import com.thiago.fintrack.dto.request.category.CategoryRequest;
import com.thiago.fintrack.dto.response.category.CategoryResponse;
import com.thiago.fintrack.security.AuthPrincipal;
import com.thiago.fintrack.service.category.CategoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> listAllCategory(@AuthenticationPrincipal AuthPrincipal principal){
        List<CategoryResponse> category = categoryService.findAll(principal.userId());
        return ResponseEntity.ok(category);
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@AuthenticationPrincipal AuthPrincipal principal,
                                                           @RequestBody @Valid CategoryRequest request){
        CategoryResponse created = categoryService.create(principal.userId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@AuthenticationPrincipal AuthPrincipal principal,
                                                           @PathVariable("id") Long categoryId,
                                                           @RequestBody @Valid CategoryRequest request){
        CategoryResponse update = categoryService.update(principal.userId(), categoryId, request);
        return ResponseEntity.ok(update);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@AuthenticationPrincipal AuthPrincipal principal,
                                               @PathVariable("id") Long categoryId){
        categoryService.delete(principal.userId(), categoryId);
        return ResponseEntity.noContent().build();
    }


}
