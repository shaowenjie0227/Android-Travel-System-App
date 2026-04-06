package com.travel.controller;

import com.travel.entity.Travel;
import com.travel.service.TravelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/travels")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class TravelController {

    @Autowired
    private TravelService travelService;

    // 获取所有景点
    @GetMapping
    public ResponseEntity<List<Travel>> getAllTravels() {
        List<Travel> travels = travelService.getAllTravels();
        return ResponseEntity.ok(travels);
    }

    // 根据ID获取景点
    @GetMapping("/{id}")
    public ResponseEntity<Travel> getTravelById(@PathVariable Long id) {
        Optional<Travel> travel = travelService.getTravelById(id);
        return travel.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    // 根据ID获取景点并增加浏览量
    @GetMapping("/{id}/view")
    public ResponseEntity<Travel> getTravelByIdAndIncrementView(@PathVariable Long id) {
        Optional<Travel> travel = travelService.getTravelByIdAndIncrementView(id);
        return travel.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    // 创建新景点
    @PostMapping
    public ResponseEntity<Travel> createTravel(@RequestBody Travel travel) {
        try {
            System.out.println("接收到的景点数据: " + travel.toString());
            System.out.println("图片URL: " + travel.getImageUrl());
            Travel createdTravel = travelService.createTravel(travel);
            System.out.println("保存后的景点数据: " + createdTravel.toString());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTravel);
        } catch (Exception e) {
            System.err.println("创建景点失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // 更新景点
    @PutMapping("/{id}")
    public ResponseEntity<Travel> updateTravel(@PathVariable Long id, @RequestBody Travel travelDetails) {
        System.out.println("更新景点ID: " + id);
        System.out.println("接收到的更新数据: " + travelDetails.toString());
        System.out.println("更新的图片URL: " + travelDetails.getImageUrl());
        Travel updatedTravel = travelService.updateTravel(id, travelDetails);
        if (updatedTravel != null) {
            System.out.println("更新后的景点数据: " + updatedTravel.toString());
            return ResponseEntity.ok(updatedTravel);
        }
        return ResponseEntity.notFound().build();
    }

    // 删除景点
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravel(@PathVariable Long id) {
        boolean deleted = travelService.deleteTravel(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // 根据标题搜索景点
    @GetMapping("/search/title")
    public ResponseEntity<List<Travel>> searchTravelsByTitle(@RequestParam String title) {
        List<Travel> travels = travelService.searchByTitle(title);
        return ResponseEntity.ok(travels);
    }

    // 根据位置搜索景点
    @GetMapping("/search/location")
    public ResponseEntity<List<Travel>> searchTravelsByLocation(@RequestParam String location) {
        List<Travel> travels = travelService.searchByLocation(location);
        return ResponseEntity.ok(travels);
    }

    // 根据标签搜索景点
    @GetMapping("/search/tag")
    public ResponseEntity<List<Travel>> searchTravelsByTag(@RequestParam String tag) {
        List<Travel> travels = travelService.searchByTag(tag);
        return ResponseEntity.ok(travels);
    }

    // 通用搜索（搜索标题和位置）
    @GetMapping("/search")
    public ResponseEntity<List<Travel>> searchTravels(@RequestParam String keyword) {
        List<Travel> titleResults = travelService.searchByTitle(keyword);
        List<Travel> locationResults = travelService.searchByLocation(keyword);

        // 合并结果并去重
        titleResults.addAll(locationResults);
        List<Travel> uniqueResults = titleResults.stream()
                .distinct()
                .toList();

        return ResponseEntity.ok(uniqueResults);
    }

    // 获取热门景点
    @GetMapping("/popular")
    public ResponseEntity<List<Travel>> getPopularTravels() {
        List<Travel> travels = travelService.getPopularTravels();
        return ResponseEntity.ok(travels);
    }

    // 获取热门景点（浏览量大于指定值）
    @GetMapping("/popular/{minViewCount}")
    public ResponseEntity<List<Travel>> getPopularTravels(@PathVariable Long minViewCount) {
        List<Travel> travels = travelService.getPopularTravels(minViewCount);
        return ResponseEntity.ok(travels);
    }

    // 根据浏览量范围查找景点
    @GetMapping("/viewcount")
    public ResponseEntity<List<Travel>> getTravelsByViewCount(
            @RequestParam Long minViewCount,
            @RequestParam Long maxViewCount) {
        List<Travel> travels = travelService.getTravelsByViewCountRange(minViewCount, maxViewCount);
        return ResponseEntity.ok(travels);
    }

    // 根据经纬度查找附近景点
    @GetMapping("/nearby")
    public ResponseEntity<List<Travel>> getNearbyTravels(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "0.1") Double range) {
        List<Travel> travels = travelService.getNearbyTravels(latitude, longitude, range);
        return ResponseEntity.ok(travels);
    }

    // 根据价格范围查找景点
    @GetMapping("/price")
    public ResponseEntity<List<Travel>> getTravelsByPrice(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        List<Travel> travels = travelService.getTravelsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(travels);
    }

    // 按价格升序获取景点
    @GetMapping("/price/asc")
    public ResponseEntity<List<Travel>> getTravelsByPriceAsc() {
        List<Travel> travels = travelService.getTravelsByPriceAsc();
        return ResponseEntity.ok(travels);
    }

    // 按价格降序获取景点
    @GetMapping("/price/desc")
    public ResponseEntity<List<Travel>> getTravelsByPriceDesc() {
        List<Travel> travels = travelService.getTravelsByPriceDesc();
        return ResponseEntity.ok(travels);
    }

    // 按推荐数量排序获取景点
    @GetMapping("/recommendations/sorted")
    public ResponseEntity<List<Travel>> getTravelsByRecommendationCount() {
        try {
            List<Travel> travels = travelService.getTravelsByRecommendationCount();
            return ResponseEntity.ok(travels);
        } catch (Exception e) {
            System.err.println("按推荐数量排序获取景点失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
