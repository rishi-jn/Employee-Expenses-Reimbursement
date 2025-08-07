package in.zeta.employeeExpenseManagement.service;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    @PostConstruct
    public void logCloudinaryConfig() {
        Map<?, ?> config = cloudinary.config.asMap();
        System.out.println("=== Cloudinary Configuration ===");
        System.out.println("Cloud name: " + config.get("cloud_name"));
        System.out.println("API key: " + config.get("api_key"));
        System.out.println("================================");
    }

    public String uploadFile(MultipartFile file) {
        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    Map.of("resource_type", "raw")
            );
            String secureUrl = uploadResult.get("secure_url").toString();
            String viewableUrl = secureUrl.replace("/upload/", "/upload/fl_attachment:receipt/");
            return viewableUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file to Cloudinary", e);
        }
    }

}
