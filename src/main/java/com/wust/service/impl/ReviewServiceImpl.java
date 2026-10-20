package com.wust.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.dto.UserDTO;
import com.wust.mapper.ReviewMapper;
import com.wust.pojo.Doctor;
import com.wust.pojo.Registration;
import com.wust.pojo.Review;
import com.wust.service.DoctorService;
import com.wust.service.RegistrationService;
import com.wust.service.ReviewService;
import com.wust.utils.Result;
import com.wust.utils.UserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评价表service实现类
 */

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private DoctorService doctorService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result add(Review review) {
        Long userId = UserHolder.getUser().getId();
        Long registrationId = review.getRegistrationId();

        // 1. 查挂号记录
        Registration registration = registrationService.getById(registrationId);
        if (registration == null) {
            return Result.fail("挂号记录不存在");
        }

        // 2. 校验归属（核心）
        if (!registration.getUserId().equals(userId)) {
            return Result.fail("无权评价他人的挂号");
        }

        // 3. 校验状态（只有已完成能评价）
        if (registration.getStatus() != 1) {
            return Result.fail("只有已完成的挂号才能评价");
        }

        // 4. 校验是否已评价
        Integer count = lambdaQuery()
                .eq(Review::getRegistrationId, registrationId)
                .count();
        if (count > 0) {
            return Result.fail("该挂号已评价");
        }

        // 5. 后端补全，不信任前端
        review.setId(null);
        review.setUserId(userId);
        review.setDoctorId(registration.getDoctorId());
        save(review);

        return Result.ok(review.getId());
    }

    @Override
    public Result delete(Long reviewId) {
        // 获取userid
        Long userId = UserHolder.getUser().getId();

        // 条件删除：必须是自己的评价
        boolean success = lambdaUpdate()
                .eq(Review::getId, reviewId)
                .eq(Review::getUserId, userId)
                .remove();
        if (!success) {
            return Result.fail("评价不存在或无权删除");
        }

        return Result.ok("删除成功");
    }

    @Override
    public Result getDoctorReviews(Long doctorId) {
        // 判断医生是否存在
        Doctor doctor = doctorService.getById(doctorId);
        // 不存在，返回错误
        if(doctor==null){
            return Result.fail("您查询的医生不存在，请仔细确认");
        }
        // 存在，根据医生id查评价表
        List<Review> doctorReviews = query()
                .eq("doctor_id", doctorId)
                .orderByDesc("create_time") //按时间顺序
                .last("limit 20") //展示前20条
                .list();
        return Result.ok(doctorReviews);
    }

    @Override
    public Result getMyReviews() {
        // 获得当前登录对象
        UserDTO user = UserHolder.getUser();
        // 判断是否存在
        // 不存在，返回错误
        if(user==null){
            return Result.fail("您还未登录，请先登录");
        }

        // 存在
        // 获取userid
        Long userId = user.getId();
        // 通过userid查询评价表
        List<Review> UserReviews = query()
                .eq("user_id", userId)
                .orderByDesc("create_time")
                .list();
        return Result.ok(UserReviews);
    }

    @Override
    public Result getDoctorRating(Long doctorId) {
        // 判断医生是否存在
        Doctor doctor = doctorService.getById(doctorId);
        // 不存在，返回错误
        if(doctor==null){
            return Result.fail("您查询的医生不存在，请仔细确认");
        }
        // 存在，查询
        List<Review> doctorReviews = query()
                .eq("doctor_id", doctorId)
                .list();
        // 判断评价表是否为0
        int size = doctorReviews.size();
        if(size==0){
            return Result.ok(0.0);
        }
        // 获取评分总和
        int sum =doctorReviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        // 求平均值
        double x = Math.round((double) sum / size * 10) / 10.0;
        return Result.ok(x);
    }
}
