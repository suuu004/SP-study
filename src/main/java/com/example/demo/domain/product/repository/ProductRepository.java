package com.example.demo.domain.product.repository;

import com.example.demo.domain.product.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("""
				select p
				from Product p
				join fetch p.series
				""")
    List<Product> findAllWithSeries();


}
