package com.example.shelfmaster.service;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.service.mapper.CategoryMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    CategoryDto create(CategoryDto categoryDto) {
        if (categoryDto == null) {
            throw new IllegalArgumentException(
                    "CategoryDto cannot be null."
            );
        }
        log.info("Creating constraint with name '{}'", categoryDto.getName());
        if (categoryRepository.existsByName(categoryDto.getName()))
            throw new IllegalArgumentException(
                    "Constraint with name " + categoryDto.getName() + " already exists"
            );
        validateCategoryDto(categoryDto);
        Category category = categoryMapper.convertToEntity(categoryDto);
        return categoryMapper.convertToDto(categoryRepository.save(category));
    }

    private void validateCategoryDto(CategoryDto categoryDto) {
        if (categoryDto.getName() == null) {
            throw new IllegalArgumentException(
                    "Category name cannot be null"
            );
        }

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

    EntityDto getById(ID id);

    List<EntityDto> getAll();

    EntityDto updateById(ID id, EntityDto entity);

    void deleteById(ID id);
}
