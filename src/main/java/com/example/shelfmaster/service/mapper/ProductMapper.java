package com.example.shelfmaster.service.mapper;

import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.StockRepository;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class ProductMapper implements EntityMapper<Product, ProductDto>{
    private final ModelMapper modelMapper;
    private final CategoryRepository categoryRepository;
    private final StockRepository stockRepository;

    public ProductMapper(ModelMapper modelMapper, CategoryRepository categoryRepository,
                         StockRepository stockRepository) {
        this.modelMapper = modelMapper;
        this.categoryRepository = categoryRepository;
        this.stockRepository = stockRepository;
    }

    @PostConstruct
    public void setupMapper() {
        modelMapper.emptyTypeMap(ProductDto.class, Product.class)
                .addMappings(mapper -> {
                    mapper.map(ProductDto::getId, Product::setId);
                    mapper.map(ProductDto::getName, Product::setName);
                    mapper.map(ProductDto::getDescription, Product::setDescription);
                    mapper.skip(Product::setCategories);
                    mapper.skip(Product::setStocks);
                });

        modelMapper.emptyTypeMap(Product.class, ProductDto.class)
                .addMappings(mapper -> {
                    mapper.map(Product::getId, ProductDto::setId);
                    mapper.map(Product::getName, ProductDto::setName);
                    mapper.map(Product::getDescription, ProductDto::setDescription);
                    mapper.skip(ProductDto::setCategoryIds);
                    mapper.skip(ProductDto::setStockIds);
                });
    }

    private void mapOtherClassesDtoToEntity(ProductDto productDto, Product product){
        List<Category> categories =
                (productDto.getCategoryIds() == null)
                        ? new ArrayList<>()
                        : new ArrayList<>(categoryRepository.findAllById(productDto.getCategoryIds()));

        if (product.getCategories() == null) {
            product.setCategories(categories);
        } else {
            product.getCategories().clear();
            product.getCategories().addAll(categories);
        }

        List<Stock> stocks =
                (productDto.getStockIds() == null)
                        ? new ArrayList<>()
                        : new ArrayList<>(stockRepository.findAllById(productDto.getStockIds()));

        if (product.getStocks() == null) {
            product.setStocks(stocks);
        } else {
            product.getStocks().clear();
            product.getStocks().addAll(stocks);
        }
    }

    private void mapOtherClassesEntityToDto(Product product, ProductDto productDto){
        List<UUID> categoryIds =
                (product.getCategories() == null)
                        ? new ArrayList<>()
                        : product.getCategories().stream()
                        .map(Category::getId)
                        .toList();
        productDto.setCategoryIds(categoryIds);
        List<UUID> stockIds =
                (product.getStocks() == null)
                        ? new ArrayList<>()
                        : product.getStocks().stream()
                        .map(Stock::getId)
                        .toList();
        productDto.setStockIds(stockIds);
    }

    @Override
    public Product convertToEntity(ProductDto productDto){
        Product product = modelMapper.map(productDto, Product.class);
        mapOtherClassesDtoToEntity(productDto, product);
        return product;
    }


    @Override
    public ProductDto convertToDto(Product product){
        ProductDto productDto = modelMapper.map(product, ProductDto.class);
        mapOtherClassesEntityToDto(product, productDto);
        return productDto;
    }

    @Override
    public List<ProductDto> convertManyToDto(List<Product> products) {
        return products.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public void updateEntityFromDto(ProductDto productDto, Product product){
        modelMapper.map(productDto, product);
        mapOtherClassesDtoToEntity(productDto, product);
    }
}
