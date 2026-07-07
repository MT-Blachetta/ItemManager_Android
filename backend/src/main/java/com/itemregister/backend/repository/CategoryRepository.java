package com.itemregister.backend.repository;

import com.itemregister.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByRootTrue();

    Optional<Category> findByName(String name);

    List<Category> findByParentId(Long parentId);

    List<Category> findByParentIsNull();

    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.root = false")
    List<Category> findTopLevelNonRootCategories();
}
