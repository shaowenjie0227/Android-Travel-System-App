package com.travel.service;

import com.travel.entity.Travel;
import com.travel.repository.TravelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TravelService {

    @Autowired
    private TravelRepository travelRepository;

    @Autowired
    private RecommendationService recommendationService;

    // 获取所有景点
    public List<Travel> getAllTravels() {
        return travelRepository.findAllByOrderByIdDesc();
    }

    // 根据ID获取景点
    public Optional<Travel> getTravelById(Long id) {
        return travelRepository.findById(id);
    }

    // 根据ID获取景点并增加浏览量
    public Optional<Travel> getTravelByIdAndIncrementView(Long id) {
        Optional<Travel> optionalTravel = travelRepository.findById(id);
        if (optionalTravel.isPresent()) {
            Travel travel = optionalTravel.get();
            travel.incrementViewCount();
            travelRepository.save(travel);
        }
        return optionalTravel;
    }

    // 创建新景点
    @Transactional
    public Travel createTravel(Travel travel) {
        System.out.println("=== 开始创建景点 ===");
        System.out.println("创建数据: " + travel.toString());
        Travel savedTravel = travelRepository.save(travel);
        System.out.println("创建后的数据: " + savedTravel.toString());
        System.out.println("=== 创建景点完成 ===");
        return savedTravel;
    }

    // 更新景点
    @Transactional
    public Travel updateTravel(Long id, Travel travelDetails) {
        System.out.println("=== 开始更新景点 ===");
        System.out.println("景点ID: " + id);
        System.out.println("更新数据: " + travelDetails.toString());

        Optional<Travel> optionalTravel = travelRepository.findById(id);
        if (optionalTravel.isPresent()) {
            Travel travel = optionalTravel.get();
            System.out.println("找到现有景点: " + travel.toString());

            // 保存更新前的数据用于对比
            String oldImageUrl = travel.getImageUrl();

            travel.setTitle(travelDetails.getTitle());
            travel.setDescription(travelDetails.getDescription());
            travel.setImageUrl(travelDetails.getImageUrl());

            // 特殊处理标签集合
            if (travelDetails.getTags() != null) {
                travel.getTags().clear();
                travel.getTags().addAll(travelDetails.getTags());
                System.out.println("更新标签: " + travel.getTags());
            }

            travel.setPrice(travelDetails.getPrice());
            travel.setLocation(travelDetails.getLocation());
            travel.setLatitude(travelDetails.getLatitude());
            travel.setLongitude(travelDetails.getLongitude());

            System.out.println("图片URL变化: " + oldImageUrl + " -> " + travel.getImageUrl());
            System.out.println("准备保存的数据: " + travel.toString());

            Travel savedTravel = travelRepository.save(travel);
            System.out.println("保存后的数据: " + savedTravel.toString());
            System.out.println("=== 更新景点完成 ===");

            return savedTravel;
        } else {
            System.err.println("未找到ID为 " + id + " 的景点");
            return null;
        }
    }

    // 删除景点
    public boolean deleteTravel(Long id) {
        if (travelRepository.existsById(id)) {
            travelRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // 根据标题搜索景点
    public List<Travel> searchByTitle(String title) {
        return travelRepository.findByTitleContainingIgnoreCase(title);
    }

    // 根据位置搜索景点
    public List<Travel> searchByLocation(String location) {
        return travelRepository.findByLocationContainingIgnoreCase(location);
    }

    // 根据标签搜索景点
    public List<Travel> searchByTag(String tag) {
        return travelRepository.findByTagsContaining(tag);
    }

    // 获取热门景点
    public List<Travel> getPopularTravels() {
        return travelRepository.findAllByOrderByViewCountDesc();
    }

    // 获取热门景点（浏览量大于指定值）
    public List<Travel> getPopularTravels(Long minViewCount) {
        return travelRepository.findByViewCountGreaterThanOrderByViewCountDesc(minViewCount);
    }

    // 根据浏览量范围查找景点
    public List<Travel> getTravelsByViewCountRange(Long minViewCount, Long maxViewCount) {
        return travelRepository.findByViewCountBetween(minViewCount, maxViewCount);
    }

    // 根据经纬度范围查找附近景点
    public List<Travel> getNearbyTravels(Double latitude, Double longitude, Double range) {
        // range是搜索范围（度数）
        Double minLat = latitude - range;
        Double maxLat = latitude + range;
        Double minLng = longitude - range;
        Double maxLng = longitude + range;
        return travelRepository.findByLocationRange(minLat, maxLat, minLng, maxLng);
    }

    // 根据价格范围查找景点
    public List<Travel> getTravelsByPriceRange(Double minPrice, Double maxPrice) {
        return travelRepository.findByPriceBetween(minPrice, maxPrice);
    }

    // 按价格升序获取景点
    public List<Travel> getTravelsByPriceAsc() {
        return travelRepository.findAllByOrderByPriceAsc();
    }

    // 按价格降序获取景点
    public List<Travel> getTravelsByPriceDesc() {
        return travelRepository.findAllByOrderByPriceDesc();
    }

    // 按推荐数量排序获取景点（推荐数量多的排在前面）
    public List<Travel> getTravelsByRecommendationCount() {
        try {
            // 获取按推荐数量排序的景点ID列表
            List<Long> sortedTravelIds = recommendationService.getTravelIdsByRecommendationCount();

            // 根据ID列表获取景点，保持排序
            List<Travel> sortedTravels = sortedTravelIds.stream()
                    .map(id -> travelRepository.findById(id))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());

            // 获取没有推荐的景点，添加到列表末尾
            List<Travel> allTravels = travelRepository.findAllByOrderByIdDesc();
            List<Travel> unRecommendedTravels = allTravels.stream()
                    .filter(travel -> !sortedTravelIds.contains(travel.getId()))
                    .collect(Collectors.toList());

            sortedTravels.addAll(unRecommendedTravels);
            return sortedTravels;

        } catch (Exception e) {
            System.err.println("按推荐数量排序失败，返回默认排序: " + e.getMessage());
            return getAllTravels();
        }
    }
}
