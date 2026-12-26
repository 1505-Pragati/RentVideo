package com.example.rentvideo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rentvideo.dto.VideoRequest;
import com.example.rentvideo.dto.VideoResponse;
import com.example.rentvideo.entity.Video;
import com.example.rentvideo.exception.ResourceNotFoundException;
import com.example.rentvideo.repository.VideoRepository;

@Service
public class VideoService {
    private final VideoRepository videos;

    public VideoService(VideoRepository videos) {
        this.videos = videos;
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> findAvailable() {
        List<VideoResponse> response = new ArrayList<>();
        for (Video video : videos.findAllByAvailableTrueOrderByTitleAsc()) {
            response.add(VideoResponse.from(video));
        }
        return response;
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> findAll() {
        List<VideoResponse> response = new ArrayList<>();
        for (Video video : videos.findAll()) {
            response.add(VideoResponse.from(video));
        }
        return response;
    }

    @Transactional(readOnly = true)
    public VideoResponse findById(Long id) {
        return VideoResponse.from(getVideo(id));
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = new Video(request.title().trim(), request.director().trim(),
                request.genre().trim(), request.available());
        return VideoResponse.from(videos.save(video));
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = getVideo(id);
        video.update(request.title().trim(), request.director().trim(),
                request.genre().trim(), request.available());
        return VideoResponse.from(videos.save(video));
    }

    @Transactional
    public void delete(Long id) {
        videos.delete(getVideo(id));
    }

    private Video getVideo(Long id) {
        return videos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Video", id));
    }
}
