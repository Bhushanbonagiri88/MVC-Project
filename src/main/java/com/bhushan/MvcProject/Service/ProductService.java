package com.bhushan.MvcProject.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.bhushan.MvcProject.Model.Product;
import com.bhushan.MvcProject.Model.ProductDetails;
import com.bhushan.MvcProject.Repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;

    public Product saveProduct(Product product, MultipartFile imageFile, MultipartFile videoFile) throws IOException {
        product.setId(generateCustomProductId());
        product.setCreatedBy(System.getProperty("user.name"));
        product.setCreatedAt(LocalDateTime.now());

        double basePrice = product.getPrice();
        int quantity = product.getQuantity();

        if (basePrice <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Price and quantity must be greater than zero.");
        }

        // ✅ Price calculations
        double discountPercent = 10.0;
        double discountPrice = basePrice - (basePrice * discountPercent / 100);
        double taxPercent = 18.0;
        double taxAmount = discountPrice * taxPercent / 100;
        double netAmount = discountPrice + taxAmount;
        double totalPrice = netAmount * quantity;

        ProductDetails details = new ProductDetails();
        details.setId(UUID.randomUUID().toString());
        details.setProduct(product);
        details.setDiscountPercentage(discountPercent);
        details.setDiscountPrice(discountPrice);
        details.setTaxPercentage(taxPercent);
        details.setTaxAmount(taxAmount);
        details.setNetAmount(netAmount);
        details.setTotalPrice(totalPrice);
        product.setDetails(details);

        // ✅ Save Image File
        if (imageFile != null && !imageFile.isEmpty()) {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String imageFileName = imageFile.getOriginalFilename();
            Path imagePath = Paths.get(UPLOAD_DIR, imageFileName);
            Files.write(imagePath, imageFile.getBytes());

            product.setImageUrl("/uploads/" + imageFileName);
        }

        // ✅ Save Video File
        if (videoFile != null && !videoFile.isEmpty()) {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String videoFileName = videoFile.getOriginalFilename();
            Path videoPath = Paths.get(UPLOAD_DIR, videoFileName);
            Files.write(videoPath, videoFile.getBytes());

            product.setVideoUrl("/uploads/" + videoFileName);
        }

        return productRepository.save(product);
    }


    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll();
        Collections.sort(products, (p1, p2) -> p1.getId().compareTo(p2.getId()));
        return products;
    }

    private String generateCustomProductId() {
        String prefix = "Product";
        int newIdNum = 1;
        List<Product> all = productRepository.findAll();
        if (!all.isEmpty()) {
            all.sort((a, b) -> b.getId().compareTo(a.getId()));
            String lastId = all.get(0).getId();
            try {
                String numPart = lastId.replace(prefix, "");
                newIdNum = Integer.parseInt(numPart) + 1;
            } catch (Exception e) {
                newIdNum = 1;
            }
        }
        return prefix + String.format("%03d", newIdNum);
    }

    public Product getProductById(String id) {
        return productRepository.findById(id).orElse(null);
    }

    public boolean deleteProductById(String id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    
    public Product updateProduct(Product updatedProduct, MultipartFile file) throws IOException {
        Product existing = productRepository.findById(updatedProduct.getId()).orElse(null);
        if (existing == null) return null;

        // ✅ Update fields
        existing.setName(updatedProduct.getName());
        existing.setBrand(updatedProduct.getBrand());
        existing.setPrice(updatedProduct.getPrice());
        existing.setQuantity(updatedProduct.getQuantity());
        existing.setCreatedBy(System.getProperty("user.name"));
        existing.setCreatedAt(LocalDateTime.now());

        // ✅ Recalculate prices
        double basePrice = existing.getPrice();
        int quantity = existing.getQuantity();
        double discountPercent = 10.0;
        double discountPrice = basePrice - (basePrice * discountPercent / 100);
        double taxPercent = 18.0;
        double taxAmount = discountPrice * taxPercent / 100;
        double netAmount = discountPrice + taxAmount;
        double totalPrice = netAmount * quantity;

        ProductDetails details = existing.getDetails();
        if (details == null) details = new ProductDetails();

        details.setDiscountPercentage(discountPercent);
        details.setDiscountPrice(discountPrice);
        details.setTaxPercentage(taxPercent);
        details.setTaxAmount(taxAmount);
        details.setNetAmount(netAmount);
        details.setTotalPrice(totalPrice);
        details.setProduct(existing);
        existing.setDetails(details);

        // ✅ Replace image if new one uploaded
        if (file != null && !file.isEmpty()) {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String fileName = file.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR, fileName);

            Files.write(filePath, file.getBytes());
            existing.setImageUrl("/uploads/" + fileName);
        }

        return productRepository.save(existing);
    }
    public List<Product> filterProducts(String keyword, Double minPrice, Double maxPrice) {
        return productRepository.findAll().stream()
                .filter(p -> keyword == null || keyword.isEmpty()
                        || p.getName().toLowerCase().contains(keyword.toLowerCase())
                        || p.getBrand().toLowerCase().contains(keyword.toLowerCase()))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .toList();
    }

}
