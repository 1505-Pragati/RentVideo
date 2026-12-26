package com.example.rentvideo.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rentvideo.dto.VideoRequest;
import com.example.rentvideo.dto.VideoResponse;
import com.example.rentvideo.service.VideoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    private final VideoService videos;

    public VideoController(VideoService videos) {
        this.videos = videos;
    }

    @GetMapping("/available")
    public List<VideoResponse> findAvailable() {
        return videos.findAvailable();
    }

    @GetMapping
    public List<VideoResponse> findAll() {
        return videos.findAll();
    }

    @GetMapping("/{id}")
    public VideoResponse findById(@PathVariable Long id) {
        return videos.findById(id);
    }

    @PostMapping
    public ResponseEntity<VideoResponse> create(@Valid @RequestBody VideoRequest request) {
        VideoResponse created = videos.create(request);
        return ResponseEntity.created(URI.create("/api/videos/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public VideoResponse update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return videos.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        videos.delete(id);
        return ResponseEntity.noContent().build();
    }
}
