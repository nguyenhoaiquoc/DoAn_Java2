package fit.tdc.de3DoAn1Java2.repository;

import fit.tdc.de3DoAn1Java2.Model.QrToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;

public interface QrTokenRepository extends JpaRepository<QrToken, String> {
    Optional<QrToken> findByToken(String token);
    void deleteByExpiresAtBefore(LocalDateTime time);
    
}