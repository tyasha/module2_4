package repository.impl;

import model.User;
import repository.AbstractHibernateRepository;
import repository.UserRepository;

public class UserRepositoryImpl extends AbstractHibernateRepository<User, Integer> implements UserRepository {

    public UserRepositoryImpl() {
        super(User.class);
    }
}
