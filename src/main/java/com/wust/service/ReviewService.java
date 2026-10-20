package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.pojo.Review;
import com.wust.utils.Result;

/**
 * 评价表service接口
 */

public interface ReviewService extends IService<Review> {
    Result add(Review review);

    Result delete(Long reviewId);

    Result getDoctorReviews(Long doctorId);

    Result getMyReviews();

    Result getDoctorRating(Long doctorId);
}
