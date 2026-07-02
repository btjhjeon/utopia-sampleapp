package com.github.bestheroz.standard.context.converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ConversionServiceFactoryBean;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.converter.Converter;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class ConversionServiceContext {
    @Autowired(required = false)
    private Set<Converter<?, ?>> converters;

    @Bean(name = "conversionService")
    public ConversionService getConversionService() {
        final ConversionServiceFactoryBean conversionServiceFactoryBean = new ConversionServiceFactoryBean();
        final Set<Converter<?, ?>> set = converters != null ? converters : new HashSet<>();
        set.add(new DateTimeConverter());
        set.add(new LocalDateTimeConverter());
        conversionServiceFactoryBean.setConverters(set);
        conversionServiceFactoryBean.afterPropertiesSet();
        return conversionServiceFactoryBean.getObject();
    }
}
