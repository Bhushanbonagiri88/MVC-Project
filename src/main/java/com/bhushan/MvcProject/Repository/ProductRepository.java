package com.bhushan.MvcProject.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bhushan.MvcProject.Model.Product;





@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
}
