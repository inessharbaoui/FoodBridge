package com.foodbridge.provider.endpoint;

import com.foodbridge.provider.entity.Donation;
import com.foodbridge.provider.service.DonationService;
import com.foodbridge.provider.ws.*;
import org.springframework.ws.server.endpoint.annotation.*;

@Endpoint
public class DonationEndpoint {
    private static final String NS = "http://foodbridge.com/soap";
    private final DonationService service;

    public DonationEndpoint(DonationService service) {
        this.service = service;
    }

    @PayloadRoot(namespace = NS, localPart = "publishDonationRequest")
    @ResponsePayload
    public PublishDonationResponse publish(@RequestPayload PublishDonationRequest r) {
        PublishDonationResponse response = new PublishDonationResponse();
        response.setDonation(toXml(service.publish(r.getDonorName(), r.getFoodName(), r.getCategory(),
                r.getQuantityKg(), r.getExpiryDate(), r.getPickupAddress())));
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "getAvailableDonationsRequest")
    @ResponsePayload
    public GetAvailableDonationsResponse available() {
        GetAvailableDonationsResponse response = new GetAvailableDonationsResponse();
        service.available().forEach(d -> response.getDonation().add(toXml(d)));
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "reserveDonationRequest")
    @ResponsePayload
    public ReserveDonationResponse reserve(@RequestPayload ReserveDonationRequest r) {
        ReserveDonationResponse response = new ReserveDonationResponse();
        response.setDonation(toXml(service.reserve(r.getDonationId(), r.getCharityName())));
        return response;
    }

    private DonationType toXml(Donation d) {
        DonationType x = new DonationType();
        x.setId(d.getId());
        x.setDonorName(d.getDonorName());
        x.setFoodName(d.getFoodName());
        x.setCategory(d.getCategory());
        x.setQuantityKg(d.getQuantityKg());
        x.setExpiryDate(d.getExpiryDate().toString());
        x.setPickupAddress(d.getPickupAddress());
        x.setStatus(d.getStatus());
        x.setReservedBy(d.getReservedBy());
        return x;
    }
}
