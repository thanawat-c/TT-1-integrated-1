package int221.integratedBackend.controllers;

import int221.integratedBackend.entities.Users;
import int221.integratedBackend.repositories.UsersRepository;
import int221.integratedBackend.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/v2/national-id-images")
public class NationalIdImageController {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    private final UsersRepository usersRepository;

    public NationalIdImageController(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    @GetMapping("/front/{userId}")
    public ResponseEntity<ByteArrayResource> getNationalIdPhotoFront(@PathVariable Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));

        if (user.getNationalIdPhotoFront() == null) {
            return ResponseEntity.notFound().build();
        }

        ByteArrayResource resource = new ByteArrayResource(user.getNationalIdPhotoFront());
        
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"national_id_front_" + userId + ".jpg\"")
                .body(resource);
    }

    @GetMapping("/back/{userId}")
    public ResponseEntity<ByteArrayResource> getNationalIdPhotoBack(@PathVariable Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));

        if (user.getNationalIdPhotoBack() == null) {
            return ResponseEntity.notFound().build();
        }

        ByteArrayResource resource = new ByteArrayResource(user.getNationalIdPhotoBack());
        
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"national_id_back_" + userId + ".jpg\"")
                .body(resource);
    }
}
