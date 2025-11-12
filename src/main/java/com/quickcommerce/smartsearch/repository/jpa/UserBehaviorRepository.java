package com.quickcommerce.smartsearch.repository.jpa;

import com.quickcommerce.smartsearch.model.UserBehavior;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserBehaviorRepository extends JpaRepository<UserBehavior, Long> {

    List<UserBehavior> findByUser_IdOrderByCreatedAtDesc(Long userId);
    
    List<UserBehavior> findByProduct_IdOrderByCreatedAtDesc(Long productId);
    
    List<UserBehavior> findByUser_IdAndBehaviorTypeOrderByCreatedAtDesc(Long userId, 
                                                                        UserBehavior.BehaviorType behaviorType);
    
    @Query("SELECT ub FROM UserBehavior ub WHERE ub.user.id = :userId " +
           "AND ub.createdAt >= :since ORDER BY ub.createdAt DESC")
    List<UserBehavior> findUserBehaviorSince(@Param("userId") Long userId, 
                                             @Param("since") LocalDateTime since);
    
    @Query("SELECT ub.product.id, COUNT(ub) as count FROM UserBehavior ub " +
           "WHERE ub.behaviorType = :behaviorType AND ub.createdAt >= :since " +
           "GROUP BY ub.product.id ORDER BY count DESC")
    List<Object[]> findTopProductsByBehaviorSince(@Param("behaviorType") UserBehavior.BehaviorType behaviorType,
                                                  @Param("since") LocalDateTime since);
    
    @Query("SELECT ub.product.category.id, COUNT(ub) as count FROM UserBehavior ub " +
           "WHERE ub.user.id = :userId AND ub.behaviorType IN ('VIEW', 'CLICK', 'PURCHASE') " +
           "GROUP BY ub.product.category.id ORDER BY count DESC")
    List<Object[]> findUserFavoriteCategoriesByBehavior(@Param("userId") Long userId);
    
    @Query("SELECT ub.product.brand.id, COUNT(ub) as count FROM UserBehavior ub " +
           "WHERE ub.user.id = :userId AND ub.behaviorType IN ('VIEW', 'CLICK', 'PURCHASE') " +
           "GROUP BY ub.product.brand.id ORDER BY count DESC")
    List<Object[]> findUserFavoriteBrandsByBehavior(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(ub) FROM UserBehavior ub WHERE ub.product.id = :productId " +
           "AND ub.behaviorType = :behaviorType AND ub.createdAt >= :since")
    Long countProductBehaviorSince(@Param("productId") Long productId,
                                   @Param("behaviorType") UserBehavior.BehaviorType behaviorType,
                                   @Param("since") LocalDateTime since);
    
    @Query("SELECT ub FROM UserBehavior ub WHERE ub.user.id = :userId " +
           "AND ub.behaviorType = 'PURCHASE' ORDER BY ub.createdAt DESC")
    List<UserBehavior> findUserPurchaseHistory(@Param("userId") Long userId);
    
    @Query("SELECT DISTINCT ub.product.id FROM UserBehavior ub WHERE ub.user.id = :userId " +
           "AND ub.behaviorType IN ('VIEW', 'CLICK') AND ub.createdAt >= :since")
    List<Long> findRecentlyViewedProductIds(@Param("userId") Long userId, 
                                            @Param("since") LocalDateTime since);
}