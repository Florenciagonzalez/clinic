package com.clinic.turn.configuration;

import com.clinic.turn.exception.PatientClientErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PatientFeignConfig {

    @Bean
    public ErrorDecoder errorDecoder(){
        return new PatientClientErrorDecoder();
    }
}
