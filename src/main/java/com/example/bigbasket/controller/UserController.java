package com.example.bigbasket.controller;

import com.example.bigbasket.model.Address;
import com.example.bigbasket.model.User;
import com.example.bigbasket.repository.AddressRepository;
import com.example.bigbasket.repository.UserRepository;
import com.example.bigbasket.service.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @GetMapping("/profile")
    public UserProfileResponse getProfile(HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        return UserProfileResponse.from(user);
    }

    @PutMapping("/profile")
    public UserProfileResponse updateProfile(@RequestBody UpdateProfileRequest body,
                                             HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        if (body.name != null) {
            user.setName(body.name);
        }
        if (body.password != null && !body.password.isBlank()) {
            user.setPassword(body.password); // TODO: hash
        }
        userRepository.save(user);
        return UserProfileResponse.from(user);
    }

    @GetMapping("/addresses")
    public List<Address> getAddresses(HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        return addressRepository.findByUser(user);
    }

    @PostMapping("/addresses")
    public Address addAddress(@RequestBody AddressRequest body,
                              HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Address address = new Address();
        address.setUser(user);
        address.setFullName(body.fullName);
        address.setPhone(body.phone);
        address.setLine1(body.line1);
        address.setLine2(body.line2);
        address.setCity(body.city);
        address.setState(body.state);
        address.setPostalCode(body.postalCode);
        address.setCountry(body.country);
        address.setDefault(body.isDefault);

        return addressRepository.save(address);
    }

    @PutMapping("/addresses/{id}")
    public Address updateAddress(@PathVariable Long id,
                                 @RequestBody AddressRequest body,
                                 HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Address address = addressRepository.findById(id).orElseThrow();
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Address does not belong to user");
        }

        address.setFullName(body.fullName);
        address.setPhone(body.phone);
        address.setLine1(body.line1);
        address.setLine2(body.line2);
        address.setCity(body.city);
        address.setState(body.state);
        address.setPostalCode(body.postalCode);
        address.setCountry(body.country);
        address.setDefault(body.isDefault);

        return addressRepository.save(address);
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<?> deleteAddress(@PathVariable Long id,
                                           HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Address address = addressRepository.findById(id).orElseThrow();
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Address does not belong to user");
        }
        addressRepository.delete(address);
        return ResponseEntity.ok().build();
    }

    // DTO classes

    public static class UpdateProfileRequest {
        public String name;
        public String password;
    }

    public static class UserProfileResponse {
        public Long id;
        public String name;
        public String email;
        public String role;

        public static UserProfileResponse from(User user) {
            UserProfileResponse dto = new UserProfileResponse();
            dto.id = user.getId();
            dto.name = user.getName();
            dto.email = user.getEmail();
            dto.role = user.getRole();
            return dto;
        }
    }

    public static class AddressRequest {
        public String fullName;
        public String phone;
        public String line1;
        public String line2;
        public String city;
        public String state;
        public String postalCode;
        public String country;
        public boolean isDefault;
    }
}
