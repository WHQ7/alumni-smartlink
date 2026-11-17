package com.alumni.config;

import com.alumni.entity.Major;
import com.alumni.entity.University;
import com.alumni.entity.User;
import com.alumni.entity.enums.UserStatus;
import com.alumni.repository.MajorRepository;
import com.alumni.repository.UniversityRepository;
import com.alumni.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UniversityRepository universityRepository;
    private final MajorRepository majorRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeUniversities();
        initializeMajors();
        initializeAdminUsers();
        initializeNormalUsers();
    }

    private void initializeUniversities() {
        try {
            if (universityRepository.count() == 0) {
                List<University> universities = Arrays.asList(
                    University.builder().name("清华大学").code("THU").province("北京").city("北京").active(true).build(),
                    University.builder().name("北京大学").code("PKU").province("北京").city("北京").active(true).build(),
                    University.builder().name("复旦大学").code("FDU").province("上海").city("上海").active(true).build(),
                    University.builder().name("上海交通大学").code("SJTU").province("上海").city("上海").active(true).build(),
                    University.builder().name("浙江大学").code("ZJU").province("浙江").city("杭州").active(true).build(),
                    University.builder().name("南京大学").code("NJU").province("江苏").city("南京").active(true).build(),
                    University.builder().name("中国科学技术大学").code("USTC").province("安徽").city("合肥").active(true).build(),
                    University.builder().name("武汉大学").code("WHU").province("湖北").city("武汉").active(true).build(),
                    University.builder().name("华中科技大学").code("HUST").province("湖北").city("武汉").active(true).build(),
                    University.builder().name("中山大学").code("SYSU").province("广东").city("广州").active(true).build(),
                    University.builder().name("华南理工大学").code("SCUT").province("广东").city("广州").active(true).build(),
                    University.builder().name("四川大学").code("SCU").province("四川").city("成都").active(true).build(),
                    University.builder().name("西安交通大学").code("XJTU").province("陕西").city("西安").active(true).build(),
                    University.builder().name("哈尔滨工业大学").code("HIT").province("黑龙江").city("哈尔滨").active(true).build(),
                    University.builder().name("同济大学").code("TJU").province("上海").city("上海").active(true).build(),
                    University.builder().name("北京航空航天大学").code("BUAA").province("北京").city("北京").active(true).build(),
                    University.builder().name("北京理工大学").code("BIT").province("北京").city("北京").active(true).build(),
                    University.builder().name("东南大学").code("SEU").province("江苏").city("南京").active(true).build(),
                    University.builder().name("天津大学").code("TJU2").province("天津").city("天津").active(true).build(),
                    University.builder().name("南开大学").code("NKU").province("天津").city("天津").active(true).build()
                );
                universityRepository.saveAll(universities);
                log.info("已初始化 {} 所学校数据", universities.size());
            }
        } catch (Exception e) {
            log.warn("学校数据初始化跳过（可能已存在）: {}", e.getMessage());
        }
    }

    private void initializeMajors() {
        if (majorRepository.count() == 0) {
            List<Major> majors = Arrays.asList(
                Major.builder().name("计算机科学与技术").code("CS").category("工学").active(true).build(),
                Major.builder().name("软件工程").code("SE").category("工学").active(true).build(),
                Major.builder().name("人工智能").code("AI").category("工学").active(true).build(),
                Major.builder().name("数据科学与大数据技术").code("DS").category("工学").active(true).build(),
                Major.builder().name("电子信息工程").code("EE").category("工学").active(true).build(),
                Major.builder().name("通信工程").code("TE").category("工学").active(true).build(),
                Major.builder().name("自动化").code("AU").category("工学").active(true).build(),
                Major.builder().name("机械工程").code("ME").category("工学").active(true).build(),
                Major.builder().name("电气工程及其自动化").code("EEA").category("工学").active(true).build(),
                Major.builder().name("土木工程").code("CE").category("工学").active(true).build(),
                Major.builder().name("建筑学").code("AR").category("工学").active(true).build(),
                Major.builder().name("金融学").code("FIN").category("经济学").active(true).build(),
                Major.builder().name("经济学").code("ECO").category("经济学").active(true).build(),
                Major.builder().name("会计学").code("ACC").category("管理学").active(true).build(),
                Major.builder().name("工商管理").code("BA").category("管理学").active(true).build(),
                Major.builder().name("市场营销").code("MKT").category("管理学").active(true).build(),
                Major.builder().name("人力资源管理").code("HR").category("管理学").active(true).build(),
                Major.builder().name("法学").code("LAW").category("法学").active(true).build(),
                Major.builder().name("英语").code("ENG").category("文学").active(true).build(),
                Major.builder().name("临床医学").code("MED").category("医学").active(true).build(),
                Major.builder().name("数学与应用数学").code("MATH").category("理学").active(true).build(),
                Major.builder().name("物理学").code("PHY").category("理学").active(true).build(),
                Major.builder().name("化学").code("CHEM").category("理学").active(true).build(),
                Major.builder().name("生物科学").code("BIO").category("理学").active(true).build(),
                Major.builder().name("新闻传播学").code("JOU").category("文学").active(true).build()
            );
            majorRepository.saveAll(majors);
            log.info("已初始化 {} 个专业数据", majors.size());
        }
    }

    private void initializeAdminUsers() {
        String adminPassword = "admin123";
        String encodedPassword = passwordEncoder.encode(adminPassword);

        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin != null) {
            if (!passwordEncoder.matches(adminPassword, admin.getPassword())) {
                admin.setPassword(encodedPassword);
                admin.setRole("admin");
                admin.setStatus(UserStatus.verified);
                userRepository.save(admin);
                log.info("已更新管理员账号密码: admin / admin123");
            } else {
                log.info("管理员账号密码正确，无需更新");
            }
        } else {
            User newAdmin = User.builder()
                    .username("admin")
                    .password(encodedPassword)
                    .nickname("系统管理员")
                    .email("admin@alumni.edu")
                    .phone("13800000001")
                    .graduationYear(2015)
                    .college("计算机学院")
                    .major("软件工程")
                    .location("北京")
                    .company("校友平台")
                    .role("admin")
                    .position("平台管理员")
                    .bio("负责平台运营和管理")
                    .status(UserStatus.verified)
                    .build();
            userRepository.save(newAdmin);
            log.info("已创建管理员账号: admin / admin123");
        }

        User superAdmin = userRepository.findByUsername("superadmin").orElse(null);
        if (superAdmin != null) {
            if (!passwordEncoder.matches(adminPassword, superAdmin.getPassword())) {
                superAdmin.setPassword(encodedPassword);
                superAdmin.setRole("admin");
                superAdmin.setStatus(UserStatus.verified);
                userRepository.save(superAdmin);
                log.info("已更新超级管理员账号密码: superadmin / admin123");
            }
        } else {
            User newSuperAdmin = User.builder()
                    .username("superadmin")
                    .password(encodedPassword)
                    .nickname("超级管理员")
                    .email("superadmin@alumni.edu")
                    .phone("13800000002")
                    .graduationYear(2012)
                    .college("商学院")
                    .major("工商管理")
                    .location("上海")
                    .company("校友平台")
                    .role("admin")
                    .position("超级管理员")
                    .bio("平台技术负责人")
                    .status(UserStatus.verified)
                    .build();
            userRepository.save(newSuperAdmin);
            log.info("已创建超级管理员账号: superadmin / admin123");
        }
    }

    private void initializeNormalUsers() {
        String normalPassword = "password123";
        String encodedPassword = passwordEncoder.encode(normalPassword);

        long updatedCount = userRepository.findAll().stream()
                .filter(user -> !"admin".equals(user.getRole()) && !"admin".equals(user.getUsername()))
                .filter(user -> !passwordEncoder.matches(normalPassword, user.getPassword()))
                .peek(user -> {
                    user.setPassword(encodedPassword);
                    if (user.getStatus() == null) {
                        user.setStatus(UserStatus.active);
                    }
                    userRepository.save(user);
                    log.debug("已更新用户密码: {}", user.getUsername());
                })
                .count();

        if (updatedCount > 0) {
            log.info("已更新 {} 个普通用户的密码为: password123", updatedCount);
        } else {
            log.info("所有普通用户密码正确，无需更新");
        }
    }
}
