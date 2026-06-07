package com.bai2.service.impl;

import com.bai2.dto.ArtworkDTO;
import com.bai2.entity.Account;
import com.bai2.entity.Artwork;
import com.bai2.repository.AccountRepository;
import com.bai2.repository.ArtworkRepository;
import com.bai2.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtworkServiceImpl implements ArtworkService {
    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    @Override
    public List<ArtworkDTO> getArtworks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        Account currentUser = accountRepository.findByUsername(username).orElseThrow();

        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(
                authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        List<Artwork> artworks = artworkRepository.findAll();

        if (isAdmin) {
            return artworks.stream().map(this::toDTO).toList();
        }

        return artworks.stream().filter(artwork -> artwork.isPublished() || artwork.getOwner()
                        .getId().equals(currentUser.getId())).map(this::toDTO).toList();
    }

    private ArtworkDTO toDTO(Artwork artwork) {
        return ArtworkDTO.builder().id(artwork.getId()).title(artwork.getTitle())
                .description(artwork.getDescription()).published(artwork.isPublished()).ownerUsername(
                        artwork.getOwner().getUsername()).build();
    }
}