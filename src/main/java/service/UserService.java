package service;

import model.User;

import java.util.List;

public interface UserService {
    User add(User user);
    User update(Integer id, User user);
    void delete(Integer id);
    User getById(Integer id);
    List<User> getAll();
}
