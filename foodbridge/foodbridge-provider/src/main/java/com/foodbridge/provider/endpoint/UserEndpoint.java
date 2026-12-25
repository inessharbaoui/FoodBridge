package com.foodbridge.provider.endpoint;

import com.foodbridge.provider.entity.AppUser;
import com.foodbridge.provider.service.UserService;
import com.foodbridge.provider.ws.*;
import org.springframework.ws.server.endpoint.annotation.*;

@Endpoint
public class UserEndpoint {
    private static final String NS = "http://foodbridge.com/soap";
    private final UserService service;

    public UserEndpoint(UserService service) {
        this.service = service;
    }

    @PayloadRoot(namespace = NS, localPart = "registerUserRequest")
    @ResponsePayload
    public RegisterUserResponse register(@RequestPayload RegisterUserRequest r) {
        RegisterUserResponse response = new RegisterUserResponse();
        response.setUser(toXml(service.register(r.getFullName(), r.getEmail(), r.getPassword(), r.getRole())));
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "authenticateUserRequest")
    @ResponsePayload
    public AuthenticateUserResponse login(@RequestPayload AuthenticateUserRequest r) {
        AuthenticateUserResponse response = new AuthenticateUserResponse();
        response.setUser(toXml(service.authenticate(r.getEmail(), r.getPassword())));
        return response;
    }

    private UserType toXml(AppUser u) {
        UserType x = new UserType();
        x.setId(u.getId());
        x.setFullName(u.getFullName());
        x.setEmail(u.getEmail());
        x.setRole(u.getRole());
        return x;
    }
}
