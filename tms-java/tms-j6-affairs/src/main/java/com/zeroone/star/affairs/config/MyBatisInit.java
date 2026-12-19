package com.zeroone.star.affairs.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.zeroone.star.project.components.user.UserHolder;
import jakarta.annotation.Resource;
import org.apache.ibatis.reflection.MetaObject;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * <p>
 * 描述：MP 初始化
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Configuration
@ComponentScan("com.zeroone.star.project.config.mybatis")
@MapperScan({
        "com.zeroone.star.affairs.trailer.mapper",
        "com.zeroone.star.affairs.vehicle.mapper",
        "com.zeroone.star.affairs.driver.mapper",
        "com.zeroone.star.affairs.team.mapper",
        "com.zeroone.star.affairs.syslog.mapper"
})
public class MyBatisInit {

    @Resource
    UserHolder userHolder;

    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
                try {
                    this.strictInsertFill(metaObject, "createBy", String.class,
                            userHolder.getCurrentUser().getUsername());
                } catch (Exception ignored) {
                    // 定时任务、内部调用等无登录上下文的场景不填充创建人
                }
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
                try {
                    this.strictUpdateFill(metaObject, "updateBy", String.class,
                            userHolder.getCurrentUser().getUsername());
                } catch (Exception ignored) {
                    // 定时任务、内部调用等无登录上下文的场景不填充更新人
                }
            }
        };
    }
}
