
package com.futurepath.repository;

import com.futurepath.model.ContentItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentItemRepository extends JpaRepository<ContentItem, Long> {

    List<ContentItem> findByCategoryIgnoreCase(String category);

    List<ContentItem> findByStatusIgnoreCase(String status);

    List<ContentItem> findByCategoryIgnoreCaseAndStatusIgnoreCase(
            String category,
            String status
    );

    List<ContentItem> findByCategoryIgnoreCaseAndSubcategoryIgnoreCaseAndStatusIgnoreCase(
            String category,
            String subcategory,
            String status
    );

    List<ContentItem> findByTitleContainingIgnoreCase(String title);

    long countByStatusIgnoreCase(String status);

    long countByCategoryIgnoreCase(String category);
}
