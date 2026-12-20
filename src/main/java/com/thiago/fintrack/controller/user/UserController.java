package com.thiago.fintrack.controller.user;

import com.thiago.fintrack.dto.request.user.UpdateUserRequest;
import com.thiago.fintrack.dto.response.user.UserResponse;
import com.thiago.fintrack.security.AuthPrincipal;
import com.thiago.fintrack.service.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get")
    public ResponseEntity<UserResponse> getUser(@AuthenticationPrincipal AuthPrincipal principal) {
        UserResponse user = userService.getUserById(principal.userId());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update")
    public ResponseEntity<UserResponse> updateUser(@AuthenticationPrincipal AuthPrincipal principal,
                                                   @RequestBody @Valid UpdateUserRequest userRequest){
        UserResponse updated = userService.updateUser(principal.userId(), userRequest);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteUser(@AuthenticationPrincipal AuthPrincipal principal){
        userService.deleteUser(principal.userId());
        return ResponseEntity.noContent().build();
    }
}
