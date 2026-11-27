package io.github.kevindoestechs.marketplace.user.repository;

import io.github.kevindoestechs.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
