package com.himanshu.reviewms.review;

import java.util.List;

public interface ReviewService {
    List<Review> getAllReviews(Long companyId);


    boolean createReview(Long companyId, Review review);

    Review getReview( Long reviewId);

    boolean updatereview(Long reviewId,Review review);

    boolean deleteReview(Long reviewId);


}
