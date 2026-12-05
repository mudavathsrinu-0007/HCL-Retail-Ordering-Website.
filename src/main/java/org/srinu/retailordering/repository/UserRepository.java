
package org.srinu.retailordering.repository;

import org.srinu.retailordering.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find a user by email during login.
    Optional<User> findByEmail(String email);

    // Check whether an email is already registered during signup.
    boolean existsByEmail(String email);
}
