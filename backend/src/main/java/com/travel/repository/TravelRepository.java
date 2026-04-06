package com.travel.repository;

import com.travel.entity.Travel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelRepository extends JpaRepository<Travel, Long> {

    // 根据标题查找景点
    List<Travel> findByTitleContainingIgnoreCase(String title);

    // 根据位置查找景点
    List<Travel> findByLocationContainingIgnoreCase(String location);

    // 根据标签查找景点
    @Query("SELECT t FROM Travel t JOIN t.tags tag WHERE tag LIKE %:tag%")
    List<Travel> findByTagsContaining(@Param("tag") String tag);

    // 按浏览量倒序排列（热门景点）
    List<Travel> findAllByOrderByViewCountDesc();

    // 按ID倒序排列（最新添加）
    List<Travel> findAllByOrderByIdDesc();

    // 根据浏览量范围查找景点
    List<Travel> findByViewCountBetween(Long minViewCount, Long maxViewCount);

    // 查找热门景点（浏览量大于指定值）
    List<Travel> findByViewCountGreaterThanOrderByViewCountDesc(Long minViewCount);

    // 根据价格范围查找景点
    List<Travel> findByPriceBetween(Double minPrice, Double maxPrice);

    // 按价格升序排列
    List<Travel> findAllByOrderByPriceAsc();

    // 按价格降序排列
    List<Travel> findAllByOrderByPriceDesc();

    // 根据经纬度范围查找附近景点
    @Query("SELECT t FROM Travel t WHERE t.latitude BETWEEN :minLat AND :maxLat AND t.longitude BETWEEN :minLng AND :maxLng")
    List<Travel> findByLocationRange(@Param("minLat") Double minLatitude,
                                   @Param("maxLat") Double maxLatitude,
                                   @Param("minLng") Double minLongitude,
                                   @Param("maxLng") Double maxLongitude);
}
