package int221.integratedBackend.services;

import int221.integratedBackend.dtos.request.UpdateSaleItemRequest;
import int221.integratedBackend.dtos.response.SaleItemImageResponse;
import int221.integratedBackend.entities.SaleItem;
import int221.integratedBackend.entities.SaleItemImage;
import int221.integratedBackend.exceptions.BadRequestException;
import int221.integratedBackend.exceptions.CreateFailedException;
import int221.integratedBackend.exceptions.BadRequestException;
import int221.integratedBackend.repositories.SaleItemImageRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashSet;

import int221.integratedBackend.dtos.request.AddSaleItemRequest;

@Service
public class SaleItemImageService {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    private final SaleItemImageRepository saleItemImageRepository;

    public SaleItemImageService(SaleItemImageRepository saleItemImageRepository) {
        this.saleItemImageRepository = saleItemImageRepository;
    }

    public List<SaleItemImageResponse> createImagesForSaleItem(SaleItem saleItem,
            List<AddSaleItemRequest.SaleItemImageRequest> imageRequests) {
        if (imageRequests == null || imageRequests.isEmpty()) {
            return List.of();
        }

        if (imageRequests.size() > 4) {
            throw new CreateFailedException("Cannot create more than 4 images for a sale item");
        }

        List<SaleItemImageResponse> responses = new ArrayList<>();

        try {
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            for (AddSaleItemRequest.SaleItemImageRequest imageRequest : imageRequests) {
                if (imageRequest.getImageFile() == null || imageRequest.getImageViewOrder() == null) {
                    continue;
                }

                boolean orderExists = imageRequests.stream()
                        .filter(req -> req != imageRequest && req.getImageViewOrder() != null)
                        .anyMatch(req -> req.getImageViewOrder().equals(imageRequest.getImageViewOrder()));

                if (orderExists) {
                    throw new CreateFailedException("Duplicate image view order: " + imageRequest.getImageViewOrder());
                }
                
                String originalFilename = imageRequest.getImageFile().getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
                
                Path filePath = uploadDir.resolve(uniqueFilename);
                Files.copy(imageRequest.getImageFile().getInputStream(), filePath);

                SaleItemImage image = new SaleItemImage();
                image.setSaleItem(saleItem);
                image.setFileName(uniqueFilename);
                image.setImageViewOrder(imageRequest.getImageViewOrder());
                image.setFilePath(filePath.toString());
                image.setFileSize(imageRequest.getImageFile().getSize());
                image.setContentType(imageRequest.getImageFile().getContentType());
                image.setOriginalFileName(originalFilename);

                SaleItemImage savedImage = saleItemImageRepository.save(image);
                responses.add(convertToResponse(savedImage));
            }

            return responses;

        } catch (IOException e) {
            throw new CreateFailedException("Failed to create images: " + e.getMessage());
        }
    }

    public List<SaleItemImageResponse> getSaleItemImages(Integer saleItemId) {
        List<SaleItemImage> images = saleItemImageRepository.findBySaleItemIdOrderByImageViewOrderAsc(saleItemId);
        return images.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<SaleItemImage> getSaleItemImagesEntities(Integer saleItemId) {
        return saleItemImageRepository.findBySaleItemIdOrderByImageViewOrderAsc(saleItemId);
    }

    public void deleteAllImages(Integer saleItemId) {
        List<SaleItemImage> images = saleItemImageRepository.findBySaleItemIdOrderByImageViewOrderAsc(saleItemId);

        for (SaleItemImage image : images) {
            try {
                Path filePath = Paths.get(image.getFilePath());
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            } catch (IOException e) {
                System.err.println("Failed to delete image file: " + e.getMessage());
            }
        }

    }
    
    @Transactional
    public void updateImagesForSaleItem(
            SaleItem saleItem,
            List<UpdateSaleItemRequest.SaleItemImageUpdateRequest> imageRequests) {

        if (imageRequests == null || imageRequests.isEmpty())
            return;
        try {
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir))
                Files.createDirectories(uploadDir);
        } catch (IOException ioe) {
            throw new CreateFailedException("Failed to prepare upload dir: " + ioe.getMessage());
        }
        final Set<Integer> deleteIds = imageRequests.stream()
                .filter(r -> "DELETE".equals(r.getStatus()) && r.getId() != null)
                .map(UpdateSaleItemRequest.SaleItemImageUpdateRequest::getId)
                .collect(Collectors.toSet());

        final Map<Integer, Integer> finalOrderById = imageRequests.stream()
                .filter(r -> ("MOVE".equals(r.getStatus()) || "ONLINE".equals(r.getStatus())) && r.getId() != null
                        && r.getImageViewOrder() != null)
                .collect(Collectors.toMap(
                        UpdateSaleItemRequest.SaleItemImageUpdateRequest::getId,
                        UpdateSaleItemRequest.SaleItemImageUpdateRequest::getImageViewOrder,
                        (a, b) -> b
                ));

        final List<UpdateSaleItemRequest.SaleItemImageUpdateRequest> news = imageRequests.stream()
                .filter(r -> "NEW".equals(r.getStatus()) && r.getImageFile() != null && r.getImageViewOrder() != null)
                .toList();

        {
            Set<Integer> used = new HashSet<>();
            for (Integer ord : finalOrderById.values()) {
                if (!used.add(ord)) {
                    throw new BadRequestException("Duplicate imageViewOrder in MOVE/ONLINE: " + ord);
                }
            }
        }

        List<SaleItemImage> all = saleItemImageRepository.findBySaleItemIdOrderByImageViewOrderAsc(saleItem.getId());
        Map<Integer, SaleItemImage> byId = all.stream()
                .collect(Collectors.toMap(SaleItemImage::getId, x -> x));
        for (Integer delId : deleteIds) {
            SaleItemImage img = byId.get(delId);
            if (img == null)
                continue;
            try {
                if (img.getFilePath() != null) {
                    Path filePath = Paths.get(img.getFilePath());
                    if (Files.exists(filePath))
                        Files.delete(filePath);
                }
            } catch (IOException e) {
                System.err.println("Failed to delete image file: " + e.getMessage());
            }
            saleItemImageRepository.delete(img);
            byId.remove(delId);
        }
        saleItemImageRepository.flush();
        List<SaleItemImage> survivors = new ArrayList<>(byId.values());

        for (SaleItemImage img : survivors) {
            img.setImageViewOrder(img.getImageViewOrder() + 100);
        }
        saleItemImageRepository.saveAll(survivors);
        saleItemImageRepository.flush();
        if (finalOrderById.size() != survivors.size()) {
            throw new BadRequestException("Final orders do not cover all remaining images");
        }

        Set<Integer> reservedOrders = new HashSet<>(finalOrderById.values());
        for (var n : news) {
            if (!reservedOrders.add(n.getImageViewOrder())) {
                throw new BadRequestException("Duplicate imageViewOrder with NEW: " + n.getImageViewOrder());
            }
        }

        for (Map.Entry<Integer, Integer> e : finalOrderById.entrySet()) {
            Integer id = e.getKey();
            Integer finalOrder = e.getValue();
            SaleItemImage img = byId.get(id);
            if (img == null) {
                throw new BadRequestException("Image id not found for MOVE/ONLINE: " + id);
            }
            img.setImageViewOrder(finalOrder);
        }
        saleItemImageRepository.saveAll(byId.values());
        saleItemImageRepository.flush();

        long remainCount = saleItemImageRepository.countBySaleItemId(saleItem.getId());
        if (remainCount + news.size() > 4) {
            throw new BadRequestException("Exceeds max images (4)");
        }

        for (var n : news) {
            if (saleItemImageRepository.findBySaleItemIdAndImageViewOrder(saleItem.getId(), n.getImageViewOrder())
                    .isPresent()) {
                throw new BadRequestException("Image view order " + n.getImageViewOrder() + " is already occupied");
            }
            try {
                String originalFilename = n.getImageFile().getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

                Path uploadDir = Paths.get(uploadPath);
                Path filePath = uploadDir.resolve(uniqueFilename);
                Files.copy(n.getImageFile().getInputStream(), filePath);

                SaleItemImage entity = new SaleItemImage();
                entity.setSaleItem(saleItem);
                entity.setFileName(uniqueFilename);
                entity.setImageViewOrder(n.getImageViewOrder());
                entity.setFilePath(filePath.toString());
                entity.setFileSize(n.getImageFile().getSize());
                entity.setContentType(n.getImageFile().getContentType());
                entity.setOriginalFileName(originalFilename);

                saleItemImageRepository.save(entity);
            } catch (IOException ioe) {
                throw new CreateFailedException("Failed to save new image: " + ioe.getMessage());
            }
        }
    }

    private SaleItemImageResponse convertToResponse(SaleItemImage image) {
        SaleItemImageResponse response = new SaleItemImageResponse();
        response.setId(image.getId());
        response.setFileName(image.getFileName());
        response.setImageViewOrder(image.getImageViewOrder());
        response.setOriginalFileName(image.getOriginalFileName());
        return response;
    }
}
