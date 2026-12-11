package com.example.demo.domain.collection.repository;

import com.example.demo.domain.collection.entity.CollectionItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectionRepository extends JpaRepository<CollectionItem,Long> {
    @EntityGraph(attributePaths = "product")
    List<CollectionItem> findByUserId(Long userId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);
    void deleteAllByUser_Id(Long userId);
}
