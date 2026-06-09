package ar.com.logisticasoft.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.com.logisticasoft.entity.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long>{
	  Optional<UserAccount> findByUsername(String username);
	  Optional<UserAccount> findByEmail(String email);
	
	  @Query("""
	    select u from UserAccount u
	    where lower(u.username) = lower(:login) or lower(u.email) = lower(:login)
	  """)
	  Optional<UserAccount> findByUsernameOrEmail(@Param("login") String login);
	  Optional<UserAccount> findByClerkUserId(String clerkUserId);
}
