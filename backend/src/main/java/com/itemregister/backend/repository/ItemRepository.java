package com.itemregister.backend.repository;

import com.itemregister.backend.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByCategoryId(Long categoryId);

    @Query("SELECT i FROM Item i WHERE " +
           "(:name IS NULL OR LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:categoryId IS NULL OR i.category.id = :categoryId) AND " +
           "(:tag IS NULL OR :tag MEMBER OF i.tags)")
    List<Item> findByFilters(
            @Param("name") String name,
            @Param("categoryId") Long categoryId,
            @Param("tag") String tag
    );

    @Query("SELECT DISTINCT t FROM Item i JOIN i.tags t ORDER BY t")
    List<String> findAllDistinctTags();

    List<Item> findByCategoryIsNull();
}
