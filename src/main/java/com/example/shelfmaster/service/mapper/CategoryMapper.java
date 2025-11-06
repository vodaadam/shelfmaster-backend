package com.example.shelfmaster.service.mapper;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CategoryMapper implements EntityMapper<Category, CategoryDto>{
    private ModelMapper modelMapper = new ModelMapper();
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;

    @PostConstruct
    public void setupMapper() {
        modelMapper.emptyTypeMap(CategoryDto.class, Category.class)
                .addMappings(mapper -> {
                    mapper.map(CategoryDto::getName, Category::setName);
                    mapper.map(CategoryDto::getId, Category::setId);
                    mapper.skip(Category::setProducts);
                });

        modelMapper.emptyTypeMap(Category.class, CategoryDto.class)
                .addMappings(mapper -> {
                    mapper.map(Category::getName, CategoryDto::setName);
                    mapper.map(Category::getId, CategoryDto::setId);
                    mapper.skip(CategoryDto::setProductIds);
                });
    }

    @Override
    public Category convertToEntity(CategoryDto categoryDto){

        Category category = modelMapper.map(categoryDto, Category.class);
        List<Product> products =
                (categoryDto.getProductIds() == null)
                        ? new ArrayList<>()
                        : new ArrayList<>(productRepository.findAllById(categoryDto.getProductIds()));
        category.setProducts(products);
        return category;
    }


    @Override
    public CategoryDto convertToDto(Category category){
        CategoryDto categoryDto = modelMapper.map(category, CategoryDto.class);
        List<UUID> productIds =
                (categoryDto.getProductIds() == null)
                        ? new ArrayList<>()
                        : category.getProducts().stream()
                        .map(Product::getId)
                        .toList();
        categoryDto.setProductIds(productIds);
        return categoryDto;
    }

    @Override
    public List<CategoryDto> convertManyToDto(List<Category> categories) {
        return categories.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public void updateEntityFromDto(CategoryDto categoryDto, Category category){
        modelMapper.map(categoryDto, category);
        List<Product> products =
                (categoryDto.getProductIds() == null)
                        ? new ArrayList<>()
                        : new ArrayList<>(productRepository.findAllById(categoryDto.getProductIds()));
        category.setProducts(products);
    }



}
