package service.impl;

import exception.UserNotFoundException;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository);
    }

    @Test
    void getById_found() {
        User user = new User("Yakov");
        when(userRepository.findById(5)).thenReturn(Optional.of(user));

        assertEquals(user, userService.getById(5));
    }

    @Test
    @DisplayName("getById: юзера нет → UserNotFoundException")
    void getById_notFound_throwsException() {
        when(userRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getById(5));
    }

    @Test
    void getAll() {
        List<User> users = List.of(new User("Yakov"), new User("Ivan"));
        when(userRepository.findAll()).thenReturn(users);

        assertEquals(users, userService.getAll());
    }

    @Test
    void add() {
        User user = new User("Yakov");
        User added = new User("Yakov");
        when(userRepository.add(user)).thenReturn(added);

        assertEquals(added, userService.add(user));
    }

    @Test
    void update() {
        User old = new User("Yakov");
        User newData = new User("Updated");
        when(userRepository.findById(5)).thenReturn(Optional.of(old));

        User result = userService.update(5, newData);

        assertEquals("Updated", result.getName());
        verify(userRepository).update(old);
    }

    @Test
    @DisplayName("delete: юзер удалён → repository.delete вызван")
    void delete_found() {
        when(userRepository.delete(5)).thenReturn(true);

        userService.delete(5);

        verify(userRepository).delete(5);
    }

    @Test
    @DisplayName("delete: юзера нет → UserNotFoundException")
    void delete_notFound_throwsException() {
        when(userRepository.delete(5)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.delete(5));
    }
}
