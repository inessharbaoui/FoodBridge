package com.foodbridge.consumer.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.ws.soap.client.SoapFaultClientException;

@RestControllerAdvice
public class SoapFaultHandler {
    @ExceptionHandler(SoapFaultClientException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> fault(SoapFaultClientException e) {
        return Map.of("error", e.getFaultStringOrReason());
    }
}
