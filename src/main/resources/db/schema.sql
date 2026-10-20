CREATE TABLE `user` (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                        name VARCHAR(50) NOT NULL COMMENT '用户名',
                        password VARCHAR(100) NOT NULL COMMENT '密码',
                        phone VARCHAR(15) NOT NULL UNIQUE COMMENT '电话号码',
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP
                            ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                        UNIQUE KEY uk_user_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE hospital (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '医院ID',
                          name VARCHAR(100) NOT NULL COMMENT '医院名称',
                          level VARCHAR(20) DEFAULT NULL COMMENT '医院等级',
                          province VARCHAR(20) DEFAULT NULL COMMENT '省份',
                          city VARCHAR(20) DEFAULT NULL COMMENT '城市',
                          create_time DATETIME  DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          update_time DATETIME  DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                          UNIQUE KEY uk_hospital_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医院表';

CREATE TABLE department (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '科室ID',
                            hospital_id BIGINT NOT NULL COMMENT '医院ID',
                            name VARCHAR(50) NOT NULL COMMENT '科室名称',
                            create_time DATETIME  DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            update_time DATETIME  DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                            UNIQUE KEY uk_department_hospital_name (hospital_id, name),

                            CONSTRAINT fk_department_hospital
                                FOREIGN KEY (hospital_id)
                                    REFERENCES hospital(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

CREATE TABLE doctor (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '医生ID',
                        department_id BIGINT NOT NULL COMMENT '科室ID',
                        name VARCHAR(50) NOT NULL COMMENT '医生姓名',
                        title VARCHAR(20) DEFAULT NULL COMMENT '职称',
                        introduction TEXT COMMENT '医生简介',
                        create_time DATETIME  DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        update_time DATETIME  DEFAULT CURRENT_TIMESTAMP
                            ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                        KEY idx_doctor_department (department_id),

                        CONSTRAINT fk_doctor_department
                            FOREIGN KEY (department_id)
                                REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

CREATE TABLE doctor_schedule (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '排班ID',
                                 doctor_id BIGINT NOT NULL COMMENT '医生ID',
                                 work_date DATE NOT NULL COMMENT '出诊日期',
                                 start_time TIME NOT NULL COMMENT '开始时间',
                                 end_time TIME NOT NULL COMMENT '结束时间',
                                 total_number INT NOT NULL COMMENT '总号源数',
                                 remaining_number INT NOT NULL COMMENT '剩余号源数',
                                 create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 update_time DATETIME DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                                 UNIQUE KEY uk_schedule_doctor_date_start (doctor_id, work_date, start_time),

                                 CONSTRAINT fk_schedule_doctor
                                     FOREIGN KEY (doctor_id)
                                         REFERENCES doctor(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生排班表';

CREATE TABLE registration (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '挂号ID',
                              user_id BIGINT NOT NULL COMMENT '用户ID',
                              doctor_id BIGINT NOT NULL COMMENT '医生ID',
                              schedule_id BIGINT NOT NULL COMMENT '排班ID',
                              create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '挂号时间',
                              status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0已预约 1已完成 2已取消 3已过期',
                              update_time DATETIME  DEFAULT CURRENT_TIMESTAMP
                                  ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                              KEY idx_registration_user (user_id),
                              KEY idx_registration_doctor (doctor_id),
                              KEY idx_registration_schedule (schedule_id),
                              KEY idx_registration_user_status (user_id, status),

                              CONSTRAINT fk_registration_user
                                  FOREIGN KEY (user_id)
                                      REFERENCES `user`(id),

                              CONSTRAINT fk_registration_doctor
                                  FOREIGN KEY (doctor_id)
                                      REFERENCES doctor(id),

                              CONSTRAINT fk_registration_schedule
                                  FOREIGN KEY (schedule_id)
                                      REFERENCES doctor_schedule(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='挂号表';

CREATE TABLE review (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
                        user_id BIGINT NOT NULL COMMENT '用户ID',
                        doctor_id BIGINT NOT NULL COMMENT '医生ID',
                        registration_id BIGINT NOT NULL COMMENT '挂号ID',
                        content VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
                        rating TINYINT NOT NULL COMMENT '评分：1-5',
                        create_time DATETIME  DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',

                        KEY idx_review_user (user_id),
                        KEY idx_review_doctor (doctor_id),

                        UNIQUE KEY uk_review_registration (registration_id),

                        CONSTRAINT fk_review_user
                            FOREIGN KEY (user_id)
                                REFERENCES `user`(id),

                        CONSTRAINT fk_review_doctor
                            FOREIGN KEY (doctor_id)
                                REFERENCES doctor(id),

                        CONSTRAINT fk_review_registration
                            FOREIGN KEY (registration_id)
                                REFERENCES registration(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生评价表';