package com.courseorchard.user.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.User;
import java.util.Optional;

public interface UserRepository extends Repository<User> {

    Optional<User> findByEmail(Email email);
}
