package com.bhushan.MvcProject.Controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bhushan.MvcProject.Model.Product;
import com.bhushan.MvcProject.Service.ProductService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;
    
 // ---------------- Home, About, Contact ----------------
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("product", new Product()); // For Add Product form
        return "home";
    }

    @GetMapping("/about")
    public String about() {
        return "about";  // about.html
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact"; // contact.html
    }

    @GetMapping("/products")
    public String showForm(HttpServletRequest request, Model model) {
        model.addAttribute("currentUri", request.getRequestURI());
        model.addAttribute("product", new Product());
        return "show-form";
    }

    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("file") MultipartFile file,
                              @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
                              RedirectAttributes redirectAttributes) {
        try {
            Product savedProduct = productService.saveProduct(product, file, videoFile);

            if (savedProduct != null) {
                redirectAttributes.addFlashAttribute("success", "✅ Product added successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "⚠️ Product adding failed!");
            }
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "⚠️ File upload failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "⚠️ Validation error: " + e.getMessage());
        }

        return "redirect:/getAll";
    }


    @GetMapping("/getAll")
    public String getAllProducts(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "product-table";
    }
 // Search by ID form
    @GetMapping("/search")
    public String searchProductById(@RequestParam("id") String id, Model model) {
        if (id == null || id.isEmpty()) {
            model.addAttribute("error", "⚠️ Please enter a Product ID");
            model.addAttribute("products", productService.getAllProducts());
            return "product-table";
        }

        Product product = productService.getProductById(id);
        if (product != null) {
            model.addAttribute("products", List.of(product));
        } else {
            model.addAttribute("products", List.of());
            model.addAttribute("error", "⚠️ No product found with ID: " + id);
        }
        return "product-table";
    }
    @GetMapping("/delete")
    public String deleteProduct(@RequestParam("id") String id, RedirectAttributes redirectAttributes) {
        boolean deleted = productService.deleteProductById(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "✅ Product deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "⚠️ Product not found or could not be deleted.");
        }
        return "redirect:/getAll";
    }
 // ✏️ Show edit form
    @GetMapping("/edit")
    public String editProduct(@RequestParam("id") String id, Model model) {
        Product existingProduct = productService.getProductById(id);
        if (existingProduct == null) {
            model.addAttribute("errorMessage", "⚠️ Product not found!");
            model.addAttribute("products", productService.getAllProducts());
            return "product-table";
        }
        model.addAttribute("product", existingProduct);
        return "edit-product";
    }

    // 💾 Handle update
    @PostMapping("/updateProduct")
    public String updateProduct(@ModelAttribute Product product,
                                @RequestParam("file") MultipartFile file,
                                RedirectAttributes redirectAttributes) {
        try {
            Product updated = productService.updateProduct(product, file);
            if (updated != null) {
                redirectAttributes.addFlashAttribute("successMessage", "✅ Product updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "⚠️ Product update failed!");
            }
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "⚠️ File upload failed: " + e.getMessage());
        }
        return "redirect:/getAll";
    }
    @GetMapping("/filter")
    public String filterProducts(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) Double minPrice,
                                 @RequestParam(required = false) Double maxPrice,
                                 Model model) {

        List<Product> filteredProducts;

        // If searching by ID
        if (keyword != null && keyword.toLowerCase().startsWith("product")) {
            Product productOpt = productService.getProductById(keyword);
            if (productOpt != null) {
                filteredProducts = List.of(productOpt);
            } else {
                filteredProducts = List.of();
                model.addAttribute("error", "⚠️ No product found with ID: " + keyword);
            }
        } else {
            filteredProducts = productService.filterProducts(keyword, minPrice, maxPrice);
        }

        model.addAttribute("products", filteredProducts);
        model.addAttribute("currentUri", "/filter");
        return "product-table";
    }
    
    @GetMapping("/video")
    public String showVideoPage(@RequestParam("id") String id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "video"; // returns video.html
    }


}
