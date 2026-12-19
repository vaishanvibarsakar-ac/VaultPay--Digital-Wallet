package com.vaultpay.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Check whether email already exists
    boolean existsByEmail(String email);

    // Find user by phone number
    Optional<User> findByPhone(String phone);

    // Check whether phone number already exists
    boolean existsByPhone(String phone);

	Long countByRole(Role customer);
	
	Long countByRoleAndStatus(Role role, UserStatus status);

	@Query(
	        value = """
	                SELECT u FROM User u
	                WHERE u.role = :role
	                  AND (:status IS NULL OR u.status = :status)
	                  AND (
	                      :search IS NULL
	                      OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
	                      OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
	                      OR LOWER(u.phone) LIKE LOWER(CONCAT('%', :search, '%'))
	                  )
	                """,
	        countQuery = """
	                SELECT COUNT(u) FROM User u
	                WHERE u.role = :role
	                  AND (:status IS NULL OR u.status = :status)
	                  AND (
	                      :search IS NULL
	                      OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
	                      OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
	                      OR LOWER(u.phone) LIKE LOWER(CONCAT('%', :search, '%'))
	                  )
	                """)
	Page<User> findAdminUsers(
	        @Param("role") Role role,
	        @Param("status") UserStatus status,
	        @Param("search") String search,
	        Pageable pageable);}
