package com.shanhai.tourism;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 山海旅游交流平台主应用
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@SpringBootApplication
@MapperScan("com.shanhai.tourism.*.mapper")
@EnableCaching
public class ShanhaiTourismApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShanhaiTourismApplication.class, args);
        System.out.println("""

                ========================================
                   山海旅游交流平台启动成功！
                   Shanhai Tourism Platform Started!
                ========================================
                """);
    }
}
