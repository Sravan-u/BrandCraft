package com.brandcraft.service;

import com.brandcraft.dto.*;
import com.brandcraft.model.*;
import com.brandcraft.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BrandService {

    private final BrandProjectRepository projectRepo;
    private final BrandAssetRepository assetRepo;
    private final UserRepository userRepo;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.service.url}")
    private String aiServiceUrl;

    @Transactional
    public BrandProjectResponse createProject(BrandInputRequest req, String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BrandProject project = BrandProject.builder()
                .user(user)
                .businessName(req.businessName())
                .industry(req.industry())
                .tone(req.tone())
                .keywords(req.keywords() != null ? String.join(",", req.keywords()) : "")
                .targetAudience(req.targetAudience())
                .status(BrandProject.ProjectStatus.PENDING)
                .build();

        project = projectRepo.save(project);
        return toResponse(project);
    }

    @Transactional
    public BrandProjectResponse generateBrand(Long projectId, String email) {
        BrandProject project = getProjectEntity(projectId, email);
        project.setStatus(BrandProject.ProjectStatus.GENERATING);
        projectRepo.save(project);

        try {
            Map<String, Object> aiRequest = new HashMap<>();
            aiRequest.put("project_id", project.getId());
            aiRequest.put("business_name", project.getBusinessName());
            aiRequest.put("industry", project.getIndustry());
            aiRequest.put("tone", project.getTone());
            aiRequest.put("keywords", project.getKeywords() != null
                    ? Arrays.asList(project.getKeywords().split(",")) : List.of());
            aiRequest.put("target_audience", project.getTargetAudience());

            @SuppressWarnings("unchecked")
            Map<String, Object> aiResponse = restTemplate.postForObject(
                    aiServiceUrl + "/generate/full", aiRequest, Map.class);

            if (aiResponse != null) {
                saveAsset(project, BrandAsset.AssetType.LOGO, aiResponse.get("logo"));
                saveAsset(project, BrandAsset.AssetType.COLOR_PALETTE, aiResponse.get("color_palette"));
                saveAsset(project, BrandAsset.AssetType.TAGLINE, aiResponse.get("taglines"));
                saveAsset(project, BrandAsset.AssetType.TYPOGRAPHY, aiResponse.get("typography"));
            }

            project.setStatus(BrandProject.ProjectStatus.COMPLETE);
        } catch (Exception e) {
            log.error("AI generation failed for project {}: {}", projectId, e.getMessage());
            project.setStatus(BrandProject.ProjectStatus.FAILED);
        }

        project = projectRepo.save(project);
        return toResponse(project);
    }

    public BrandProjectResponse getProject(Long projectId, String email) {
        return toResponse(getProjectEntity(projectId, email));
    }

    public List<BrandProjectResponse> listProjects(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return projectRepo.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public void deleteProject(Long projectId, String email) {
        BrandProject project = getProjectEntity(projectId, email);
        projectRepo.delete(project);
    }

    public Object exportBrandKit(Long projectId, String email) {
        BrandProject project = getProjectEntity(projectId, email);
        List<BrandAsset> assets = assetRepo.findByProjectAndIsActiveTrue(project);
        Map<String, Object> kit = new LinkedHashMap<>();
        kit.put("businessName", project.getBusinessName());
        kit.put("industry", project.getIndustry());
        kit.put("tone", project.getTone());
        for (BrandAsset asset : assets) {
            try {
                kit.put(asset.getAssetType().name().toLowerCase(),
                        objectMapper.readValue(asset.getAssetData(), Object.class));
            } catch (Exception e) {
                kit.put(asset.getAssetType().name().toLowerCase(), asset.getAssetData());
            }
        }
        return kit;
    }

    // ─── Helpers ────────────────────────────────────────────────

    private BrandProject getProjectEntity(Long projectId, String email) {
        BrandProject project = projectRepo.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        if (!project.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Access denied");
        }
        return project;
    }

    private void saveAsset(BrandProject project, BrandAsset.AssetType type, Object data) {
        try {
            String json = objectMapper.writeValueAsString(data);
            BrandAsset asset = BrandAsset.builder()
                    .project(project)
                    .assetType(type)
                    .assetData(json)
                    .version(1)
                    .isActive(true)
                    .build();
            assetRepo.save(asset);
        } catch (Exception e) {
            log.error("Failed to save asset {} for project {}", type, project.getId());
        }
    }

    private BrandProjectResponse toResponse(BrandProject p) {
        List<BrandAsset> assets = p.getId() != null ? assetRepo.findByProjectAndIsActiveTrue(p) : List.of();
        Map<String, Object> assetMap = new LinkedHashMap<>();
        for (BrandAsset a : assets) {
            try {
                assetMap.put(a.getAssetType().name().toLowerCase(),
                        objectMapper.readValue(a.getAssetData(), Object.class));
            } catch (Exception e) {
                assetMap.put(a.getAssetType().name().toLowerCase(), a.getAssetData());
            }
        }
        return new BrandProjectResponse(
                p.getId(), p.getBusinessName(), p.getIndustry(), p.getTone(),
                p.getStatus().name(), assetMap,
                p.getCreatedAt() != null ? p.getCreatedAt().toString() : null
        );
    }
}
