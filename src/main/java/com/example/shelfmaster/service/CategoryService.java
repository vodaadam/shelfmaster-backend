package com.example.shelfmaster.service;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.service.mapper.CategoryMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService implements CrudService<CategoryDto, UUID> {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryDto create(CategoryDto categoryDto) {
        if (categoryDto == null) {
            throw new IllegalArgumentException(
                    "CategoryDto cannot be null."
            );
        }
        validateCategoryDto(categoryDto);
        log.info("Creating category with name '{}'", categoryDto.getName());
        if (categoryRepository.existsByName(categoryDto.getName())) {
            throw new IllegalArgumentException(
                    "Category with name " + categoryDto.getName() + " already exists"
            );
        }
        Category category = categoryMapper.convertToEntity(categoryDto);
        return categoryMapper.convertToDto(categoryRepository.save(category));
    }

    private void validateCategoryDto(CategoryDto categoryDto) {
        if (categoryDto.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be blank"
            );
        }

        if (categoryDto.getName().length() > 255) {
            throw new IllegalArgumentException(
                    "Category name cannot be longer than 255 characters"
            );
        }
    }

    @Override
    public CategoryDto getById(UUID id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Category with id " + id + " not found"
        ));
        return categoryMapper.convertToDto(category);
    }

    @Override
    public List<CategoryDto> getAll() {
        List<Category> categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        return categoryMapper.convertManyToDto(categories);
    }

    @Override
    @Transactional
    public CategoryDto updateById(UUID id, CategoryDto categoryDto) {
        log.info("Updating category with ID '{}'", id);
        if (categoryDto == null) {
            throw new IllegalArgumentException(
                    "CategoryDto cannot be null."
            );
        }
        validateCategoryDto(categoryDto);
        Category category = categoryRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Category with id " + id + " not found"
        ));
        if (categoryRepository.existsByName(categoryDto.getName()) && !category.getName().equals(categoryDto.getName())) {
            throw new IllegalArgumentException(
                    "Product with name '" + category.getName() + "' already exists"
            );
        }
        categoryMapper.updateEntityFromDto(categoryDto, category);
        return categoryMapper.convertToDto(categoryRepository.save(category));

    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        log.info("Deleting category with ID '{}'", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Category not found with id: " + id
                ));
        categoryRepository.delete(category);
    }

    @Transactional
    public List<CategoryDto> findCategoriesWithProductsHavingStockAtLeast(int minQuantity){
        log.info("Finding categories with products having stock at least '{}'", minQuantity);
        if(minQuantity < 0){
            throw new IllegalArgumentException("Minimum quantity must be non-negative");
        }
        return categoryMapper.convertManyToDto(categoryRepository.findCategoriesWithProductsHavingStockAtLeast(minQuantity));
    }
}
