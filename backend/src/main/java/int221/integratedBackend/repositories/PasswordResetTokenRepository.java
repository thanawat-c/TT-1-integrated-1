package int221.integratedBackend.repositories;

import int221.integratedBackend.entities.PasswordResetToken;
import int221.integratedBackend.entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    long countByUserAndCreatedOnAfter(Users user, LocalDateTime threshold);
    List<PasswordResetToken> findByUserAndConsumedAtIsNull(Users user);
}
