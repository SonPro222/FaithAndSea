package com.example.faithandseas.mapper;


import com.example.faithandseas.dto.ArtistProfileDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Post;
import java.util.List;

public class ArtistProfileMapper {

    public static ArtistProfileDTO toDTO(Artist artist, List<Artwork> artworks, List<Post> posts) {
        return ArtistProfileDTO.builder()
                .artistInfo(ArtistMapper.toDTO(artist)) // Gọi mapper của Artist
                .artworks(artworks.stream().map(ArtworkMapper::toDTO).toList()) // Gọi mapper của Artwork
                .stories(posts.stream().map(PostMapper::toDTO).toList()) // Gọi mapper của Post
                .totalArtworks(artworks.size())
                .build();
    }
}