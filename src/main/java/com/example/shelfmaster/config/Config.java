package com.example.shelfmaster.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * General application configuration beans.
 */
@Configuration
public class Config {

    /**
     * Creates and configures ModelMapper.
     *
     * @return configured ModelMapper
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
                .setSkipNullEnabled(false);
        return modelMapper;
    }
}
