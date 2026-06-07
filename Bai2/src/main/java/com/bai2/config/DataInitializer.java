package com.bai2.config;

import com.bai2.entity.Account;
import com.bai2.entity.Artwork;
import com.bai2.entity.Role;
import com.bai2.repository.AccountRepository;
import com.bai2.repository.ArtworkRepository;
import com.bai2.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final PasswordEncoder passwordEncoder;
    @Bean
    CommandLineRunner init(RoleRepository roleRepository, AccountRepository accountRepository,
                           ArtworkRepository artworkRepository) {
        return args -> {
            Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN").orElseGet(() ->
                    roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build()));

            Role artistRole = roleRepository.findByRoleName("ROLE_ARTIST").orElseGet(() ->
                    roleRepository.save(Role.builder().roleName("ROLE_ARTIST").build()));

            Account admin = accountRepository.findByUsername("admin").orElseGet(() ->
                    accountRepository.save(Account.builder().username("admin").password(
                            passwordEncoder.encode("123456")).isActive(true)
                            .roles(Set.of(adminRole)).build()));

            Account artist1 = accountRepository.findByUsername("artist1").orElseGet(() ->
                    accountRepository.save(Account.builder().username("artist1").password(
                            passwordEncoder.encode("123456")).isActive(true)
                            .roles(Set.of(artistRole)).build()));


            Account artist2 = accountRepository.findByUsername("artist2").orElseGet(() ->
                    accountRepository.save(Account.builder().username("artist2").password(
                            passwordEncoder.encode("123456")).isActive(true)
                            .roles(Set.of(artistRole)).build()));

            if (artworkRepository.count() == 0) {
                artworkRepository.save(Artwork.builder().title("Mona Lisa Public")
                        .description("Public artwork").isPublished(true).owner(artist1).build());

                artworkRepository.save(Artwork.builder().title("Private Sketch A1")
                        .description("Hidden artwork artist1").isPublished(false).owner(artist1)
                        .build());

                artworkRepository.save(Artwork.builder().title("Private Sketch A2")
                        .description("Hidden artwork artist2").isPublished(false).owner(artist2)
                        .build());
            }

            System.out.println("Seed data completed!");
        };
    }
}