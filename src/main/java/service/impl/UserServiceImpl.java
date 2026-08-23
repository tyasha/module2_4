package service.impl;

import exception.ResourceInUseException;
import exception.UserNotFoundException;
import model.User;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import repository.impl.UserRepositoryImpl;
import service.UserService;

import java.util.List;

public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    public UserServiceImpl() {
        this.userRepository = new UserRepositoryImpl();
    }

    UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User add(User user) {
        User added = userRepository.add(user);
        logger.info("Created user id={}", added.getId());
        return added;
    }

    @Override
    public User update(Integer id, User user) {
        User old = getById(id);
        old.setName(user.getName());
        userRepository.update(old);
        return old;
    }

    @Override
    public void delete(Integer id) {
        boolean deleted;
        try {
            deleted = userRepository.delete(id);
        } catch (ConstraintViolationException e) {
            throw new ResourceInUseException("Cannot delete user: existing upload history references it");
        }
        if (!deleted) {
            throw new UserNotFoundException("User not found");
        }
        logger.info("Deleted user id={}", id);
    }

    @Override
    public User getById(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    @Override
    public List<User> getAll() {
        return userRepository.findAll();
    }
}
