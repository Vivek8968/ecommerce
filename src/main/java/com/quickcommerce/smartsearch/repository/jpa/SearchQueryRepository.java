package com.quickcommerce.smartsearch.repository.jpa;

import com.quickcommerce.smartsearch.model.SearchQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SearchQueryRepository extends JpaRepository<SearchQuery, Long> {

    List<SearchQuery> findByUser_IdOrderByCreatedAtDesc(Long userId);
    
    Page<SearchQuery> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    @Query("SELECT sq FROM SearchQuery sq WHERE sq.hasResults = false")
    List<SearchQuery> findQueriesWithNoResults();
    
    @Query("SELECT sq.query, COUNT(sq) as count FROM SearchQuery sq " +
           "WHERE sq.createdAt >= :since GROUP BY sq.query ORDER BY count DESC")
    List<Object[]> findTopQueriesSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT sq.query, COUNT(sq) as count FROM SearchQuery sq " +
           "WHERE sq.createdAt >= :since AND sq.hasResults = false " +
           "GROUP BY sq.query ORDER BY count DESC")
    List<Object[]> findTopFailedQueriesSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT sq FROM SearchQuery sq WHERE sq.user.id = :userId " +
           "AND sq.createdAt >= :since ORDER BY sq.createdAt DESC")
    List<SearchQuery> findUserQueriesSince(@Param("userId") Long userId, 
                                           @Param("since") LocalDateTime since);
    
    @Query("SELECT DISTINCT sq.query FROM SearchQuery sq WHERE sq.user.id = :userId " +
           "ORDER BY sq.createdAt DESC")
    List<String> findDistinctQueriesByUser(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT AVG(sq.responseTimeMs) FROM SearchQuery sq WHERE sq.createdAt >= :since")
    Double findAverageResponseTimeSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(sq) FROM SearchQuery sq WHERE sq.createdAt >= :since")
    Long countQueriesSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(sq) FROM SearchQuery sq WHERE sq.createdAt >= :since AND sq.userClicked = true")
    Long countClickedQueriesSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(sq) FROM SearchQuery sq WHERE sq.createdAt >= :since AND sq.userPurchased = true")
    Long countConvertedQueriesSince(@Param("since") LocalDateTime since);
}