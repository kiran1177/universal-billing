
package com.billing.universal_billing;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    public record StaffRequest(
        String username,
        String password
    ) {
    }

    @PostMapping("/staff")
    public Map<String, String> createStaff(
            @RequestBody StaffRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Request body is required"
            );
        }

        try {
            UserAccount staff = staffService.createStaff(
                request.username(),
                request.password()
            );

            return Map.of(
                "message", "Staff account created successfully",
                "username", staff.getUsername(),
                "role", staff.getRole().name()
            );

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
            );
        }
    }
}
