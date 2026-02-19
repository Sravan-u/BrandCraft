package com.brandcraft.repository;

import com.brandcraft.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
interface _placeholder {} // marker

// UserRepository.java
@Repository
interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}

// BrandProjectRepository.java
@Repository
interface BrandProjectRepository extends JpaRepository<BrandProject, Long> {
    List<BrandProject> findByUserOrderByCreatedAtDesc(User user);
}

// BrandAssetRepository.java
@Repository
interface BrandAssetRepository extends JpaRepository<BrandAsset, Long> {
    List<BrandAsset> findByProjectAndIsActiveTrue(BrandProject project);
    List<BrandAsset> findByProjectAndAssetTypeAndIsActiveTrue(
            BrandProject project, BrandAsset.AssetType assetType);
}
