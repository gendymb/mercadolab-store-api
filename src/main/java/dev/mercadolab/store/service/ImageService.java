package dev.mercadolab.store.service;

import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final S3Client s3Client;

    @Value("${cloud.aws.s3.bucket-name}")
    private String bucketName;

    public String uploadImage(MultipartFile file, String folderName) {
        try {
            String extension = getExtension(file);
            String fileName = UUID.randomUUID() + "." + extension;

            byte[] imageInBytes;
            if (!extension.equals("webp")) {
                imageInBytes = compressedImage(file, extension);
            }else {
                imageInBytes = file.getBytes();
            }

            String key = "dev/" + folderName + "/" + fileName;

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(imageInBytes));

            String region = s3Client.serviceClientConfiguration().region().id();
            return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);

        } catch (Exception e) {
            throw new RuntimeException("Error uploading image to S3: " + e.getMessage());
        }
    }

    public void deleteImage(String imageUrl) {
        try {
            String key = extractKeyFromUrl(imageUrl);

            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);

        } catch (Exception e) {
            throw new RuntimeException("Error deleting image from S3. ", e);
        }
    }

    private String extractKeyFromUrl(String imageUrl) {
        int index = imageUrl.indexOf(".amazonaws.com/");
        if (index == -1) {
            throw new IllegalArgumentException("Invalid S3 URL: " + imageUrl);
        }
        return imageUrl.substring(index + ".amazonaws.com/".length());
    }

    private String getExtension(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File Empty");
        }
        String contentType = file.getContentType();
        if (!List.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
            throw new IllegalArgumentException("Only images type JPG, PNG o WEBP");
        }

        String originalFilename = file.getOriginalFilename();
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
    }

    private byte[] compressedImage(MultipartFile file, String extension) {
        try {
            InputStream inputStream = file.getInputStream();
            BufferedImage originalImage = ImageIO.read(inputStream);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Thumbnails.of(originalImage)
                    .size(1200, 1200)
                    .outputQuality(0.8)
                    .outputFormat(extension)
                    .toOutputStream(outputStream);

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error compressing image. ", e);
        }
    }

}

