package com.patrachar.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.patrachar.constant.AppConstants;
import com.patrachar.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

@Slf4j
@Service
public class CloudinaryService {

    private static final int DELETE_BATCH_SIZE = 100;

    private final Cloudinary cloudinary;
    private final Executor cloudinaryExecutor;

    public CloudinaryService(Cloudinary cloudinary,
                             @Qualifier("cloudinaryExecutor") Executor cloudinaryExecutor) {
        this.cloudinary = cloudinary;
        this.cloudinaryExecutor = cloudinaryExecutor;
    }

    public record UploadResult(String publicId, String url) {
    }

    public UploadResult uploadFile(MultipartFile file) {
        validateSingleFile(file);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", AppConstants.CLOUDINARY_FOLDER,
                            "resource_type", "auto",
                            "public_id", UUID.randomUUID().toString()
                    )
            );
            String publicId = String.valueOf(result.get("public_id"));
            String url = String.valueOf(result.get("secure_url"));
            return new UploadResult(publicId, url);
        } catch (IOException ex) {
            log.error("Cloudinary upload failed for file {}", file.getOriginalFilename(), ex);
            throw new IllegalStateException("Failed to upload file to Cloudinary", ex);
        }
    }

    public List<UploadResult> uploadFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new BadRequestException("Please upload at least 1 file");
        }
        if (files.size() > AppConstants.MAX_FILES_PER_MESSAGE) {
            throw new BadRequestException("Cannot upload more than " + AppConstants.MAX_FILES_PER_MESSAGE + " files at once");
        }

        files.forEach(this::validateSingleFile);

        List<String> uploadedIds = Collections.synchronizedList(new ArrayList<>());
        List<CompletableFuture<UploadResult>> futures = files.stream()
                .map(file -> CompletableFuture.supplyAsync(() -> {
                    UploadResult res = uploadFile(file);
                    uploadedIds.add(res.publicId());
                    return res;
                }, cloudinaryExecutor))
                .toList();

        try {
            return futures.stream()
                    .map(CompletableFuture::join)
                    .toList();
        } catch (CompletionException ex) {
            deleteFiles(uploadedIds);
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtimeEx) {
                throw runtimeEx;
            }
            throw new IllegalStateException("Failed to upload attachments", cause);
        }
    }

    public void deleteFiles(List<String> publicIds) {
        if (publicIds == null || publicIds.isEmpty()) {
            return;
        }

        for (int i = 0; i < publicIds.size(); i += DELETE_BATCH_SIZE) {
            List<String> batch = publicIds.subList(i, Math.min(i + DELETE_BATCH_SIZE, publicIds.size()));
            for (String resourceType : List.of("image", "video", "raw")) {
                try {
                    cloudinary.api().deleteResources(
                            batch,
                            ObjectUtils.asMap("resource_type", resourceType)
                    );
                } catch (Exception ex) {
                    log.warn("Failed to delete Cloudinary {} resources batch {}", resourceType, batch, ex);
                }
            }
        }
    }

    private void validateSingleFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file cannot be empty");
        }
        if (file.getSize() > AppConstants.MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File exceeds 5 MB limit");
        }
    }
}
