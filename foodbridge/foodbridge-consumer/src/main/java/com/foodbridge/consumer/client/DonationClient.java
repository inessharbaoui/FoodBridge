package com.foodbridge.consumer.client;

import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;

@Component
public class DonationClient {
    private final WebServiceTemplate template;

    public DonationClient(WebServiceTemplate template) {
        this.template = template;
    }

    public Object call(Object request) {
        return template.marshalSendAndReceive(request);
    }
}
