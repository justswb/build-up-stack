package com.example.demo.auth.adapter.out.persistence;

import java.util.Optional;

import org.springframework.data.repository.Repository;

interface UserJpaRepository extends Repository<UserJpaEntity, Long> {

	Optional<UserJpaEntity> findByUsername(String username);

	UserJpaEntity save(UserJpaEntity user);

}
