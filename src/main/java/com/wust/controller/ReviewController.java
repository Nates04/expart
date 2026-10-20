package com.wust.controller;

import com.wust.pojo.Review;
import com.wust.service.ReviewService;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.websocket.server.PathParam;

/**
 * 前端控制器
 * 评价表
 */

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 新增本人评价
     */
    @PostMapping
    private Result add(@RequestBody Review review) {
        return reviewService.add(review);
    }

    /**
     * 删除本人评价
     */
    @DeleteMapping
    private Result delete(@PathParam("reviewId") Long reviewId) {
        return reviewService.delete(reviewId);
    }

    /**
     * 获取某医生的评价表
     */
    @GetMapping("/doctor/{doctorId}")
    private Result getDoctorReviews(@PathVariable Long doctorId) {
        return reviewService.getDoctorReviews(doctorId);
    }

    /**
     * 查看个人评价
     */
    @GetMapping("/my")
    private Result getMyReviews() {
        return reviewService.getMyReviews();
    }

    /**
     * 查看医生评分统计
     */
    @GetMapping("/doctorrating/{doctorId}")
    private Result getDoctorRating(@PathVariable Long doctorId) {
        return reviewService.getDoctorRating(doctorId);
    }
}
