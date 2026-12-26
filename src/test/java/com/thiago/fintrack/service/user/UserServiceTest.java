package com.thiago.fintrack.service.user;

import com.thiago.fintrack.dto.request.user.UpdateUserRequest;
import com.thiago.fintrack.dto.response.user.UserResponse;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.exception.NotFoundException;
import com.thiago.fintrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserByIdShouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User(1L, "Thiago")));

        UserResponse response = userService.getUserById(1L);

        assertEquals(1L, response.id());
        assertEquals("Thiago", response.name());
    }

    @Test
    void updateUserShouldChangeName() {
        User user = new User(1L, "Antigo");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.updateUser(1L, new UpdateUserRequest("Novo"));

        assertEquals("Novo", response.name());
        assertEquals("Novo", user.getName());
        assertEquals(1L, response.id());
        verify(userRepository).findById(1L);
    }

    @Test
    void deleteUserShouldRemoveExistingUser() {
        User user = new User(1L, "Thiago");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void getUserByIdShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void updateUserShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> userService.updateUser(99L, new UpdateUserRequest("Novo")));
    }

    @Test
    void deleteUserShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.deleteUser(99L));

        verify(userRepository, never()).delete(any(User.class));
    }
}
