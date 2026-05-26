package btvn.it211_ss10_ex2.repository;

import btvn.it211_ss10_ex2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}