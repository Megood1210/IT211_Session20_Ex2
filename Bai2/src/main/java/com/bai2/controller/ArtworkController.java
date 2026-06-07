package com.bai2.controller;

import com.bai2.dto.ArtworkDTO;
import com.bai2.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gallery/artworks")
@RequiredArgsConstructor
public class ArtworkController {
    private final ArtworkService artworkService;

    @GetMapping
    public List<ArtworkDTO> getArtworks() {
        return artworkService.getArtworks();
    }
}