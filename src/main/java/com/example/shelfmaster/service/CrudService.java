package com.example.shelfmaster.service;

import java.util.List;

public interface CrudService<EntityDto, ID> {
    EntityDto create(EntityDto entity);

    EntityDto getById(ID id);

    List<EntityDto> getAll();

    EntityDto updateById(ID id, EntityDto entity);

    void deleteById(ID id);
}

