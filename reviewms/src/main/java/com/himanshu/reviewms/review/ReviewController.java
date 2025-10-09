package com.himanshu.reviewms.review;

import com.himanshu.reviewms.review.messages.ReviewMessageProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
    private  ReviewService reviewService;
    private  ReviewMessageProducer reviewMessageProducer;

    public ReviewController(ReviewService reviewService,ReviewMessageProducer reviewMessageProducer) {
        this.reviewService = reviewService;
        this.reviewMessageProducer=reviewMessageProducer;
    }
    @GetMapping
    public ResponseEntity<List<Review>> GetAllReviews(@RequestParam Long companyId){
        List<Review> reviews= reviewService.getAllReviews(companyId);
        if(reviews!=null){
            return  new ResponseEntity<>(reviews , HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

    }
    @PostMapping
    public ResponseEntity<String>CreateReview(@RequestParam Long companyId,@RequestBody Review review){
        boolean isReviewSaved= reviewService.createReview(companyId,review);
        if(isReviewSaved) {
            reviewMessageProducer.sendMessage(review);
            return new ResponseEntity<>("Review added Successfully", HttpStatus.CREATED);
        }
        else{
            return new ResponseEntity<>("Review not addes", HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/{reviewId}")
    public ResponseEntity<Review>getReviewById(@PathVariable
    Long reviewId){
        Review review=  reviewService.getReview(reviewId);
        return new ResponseEntity<>(review,HttpStatus.OK);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<String>UpdateReview(@PathVariable Long reviewId,@RequestBody Review review){
        boolean reviewupdate=  reviewService.updatereview(reviewId,review);
        if(reviewupdate) {
            return new ResponseEntity<>("update Revirew successfully", HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("Review not update", HttpStatus.NOT_FOUND);
        }
    }
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String>DeleteReview(@PathVariable Long reviewId){
        boolean deleteReview=reviewService.deleteReview(reviewId);
        if(deleteReview) {
            return new ResponseEntity<>("Delete the Review successfully", HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("Not delete Review", HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/averageRating")
         public Double getAverageRating( @RequestParam  Long companyId){
          List<Review> reviews= reviewService.getAllReviews(companyId);
           return reviews.stream().mapToDouble(Review::getRating).average().orElse(0.0);
         }
}
