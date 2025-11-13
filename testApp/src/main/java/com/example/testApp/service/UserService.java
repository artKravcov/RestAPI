package com.example.testApp.service;

import com.example.testApp.entity.User;
import com.example.testApp.repository.RefreshTokenRepository;
import com.example.testApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Value("${uploads.dir}")
    private String uploadsDir;

    public String uploadAvatar(String username, MultipartFile file) throws IOException {
        // Knowing that JwtAuthentication filter sets user details in the SecurityContextHolder,
        // how could you avoid getting the user from the DB here again?
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        User user = userOpt.get();
        Path uploadPath = Paths.get(uploadsDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String fileName = user.getId() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());
        String url = "/uploads/" + fileName;
        user.setAvatarUrl(url);
        // What will eventually happen if many users upload many avatars?
        userRepository.save(user);
        messagingTemplate.convertAndSendToUser(username, "/topic/avatar", Map.of("type", "avatar_changed", "url", url));  // Updated
        return url;
    }

    public void deleteUser(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        User user = userOpt.get();
        if (user.getAvatarUrl() != null) {
            File avatarFile = new File(uploadsDir + user.getAvatarUrl().substring(9));
            if (avatarFile.exists()) {
                avatarFile.delete();
            }
        }

        refreshTokenRepository.deleteByUserId(user.getId());

        userRepository.delete(user);

    }
}