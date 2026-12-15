package com.thiago.fintrack.controller.user;

import com.thiago.fintrack.dto.request.user.UpdateUserRequest;
import com.thiago.fintrack.dto.request.user.UserRequest;
import com.thiago.fintrack.dto.response.user.UserResponse;
import com.thiago.fintrack.service.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @GetMapping("/get")
    public ResponseEntity<UserResponse> getUserById(@RequestParam Long userId) {
        UserResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/create")
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid UserRequest request){
        UserResponse created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/update")
    public ResponseEntity<UserResponse> updateUser(@RequestParam Long userId,
                                                   @RequestBody @Valid UpdateUserRequest userRequest){
        UserResponse updated = userService.updateUser(userId, userRequest);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteUser(@RequestParam Long userId){
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
