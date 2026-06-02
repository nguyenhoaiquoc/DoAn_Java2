package fit.tdc.de3DoAn1Java2.repository;

import fit.tdc.de3DoAn1Java2.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
