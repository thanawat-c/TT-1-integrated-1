package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.Users;
import int221.integratedBackend.enums.UserTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UsersRepository extends JpaRepository<Users, Long> {
    Users findByEmail(String email);

    Optional<Users> findByIdAndUserType(Long id, UserTypes userType);

    Optional<Users> findById(Long id);
}