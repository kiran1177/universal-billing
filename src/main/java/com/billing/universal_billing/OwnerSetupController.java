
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
public class OwnerSetupController {

    private final OwnerSetupService ownerSetupService;

    public OwnerSetupController(OwnerSetupService ownerSetupService) {
        this.ownerSetupService = ownerSetupService;
    }

    public record OwnerSetupRequest(
        String setupKey,
        String username,
        String password
    ) {
    }

    @PostMapping("/setup-owner")
    public Map<String, String> setupOwner(
            @RequestBody OwnerSetupRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Request body is required"
            );
        }

        try {
            UserAccount owner = ownerSetupService.createFirstOwner(
                request.setupKey(),
                request.username(),
                request.password()
            );

            return Map.of(
                "message", "Owner account created successfully",
                "username", owner.getUsername(),
                "role", owner.getRole().name()
            );

        } catch (SecurityException e) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, e.getMessage()
            );

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, e.getMessage()
            );

        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, e.getMessage()
            );
        }
    }
}
