package com.epam.rd.autocode.spring.project.conf;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.modelmapper.config.Configuration.AccessLevel.PRIVATE;

@Configuration
public class BaseConfig{
    @Bean(name = "myModelMapper")
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
