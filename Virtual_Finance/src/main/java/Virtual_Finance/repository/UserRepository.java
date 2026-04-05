package Virtual_Finance.repository;

import Virtual_Finance.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmailIgnoreCaseAndDeletedFalse(String email);

	boolean existsByEmailIgnoreCaseAndDeletedFalse(String email);

	Page<User> findByDeletedFalse(Pageable pageable);
}
