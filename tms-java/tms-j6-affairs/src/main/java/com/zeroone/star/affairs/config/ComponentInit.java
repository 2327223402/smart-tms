package com.zeroone.star.affairs.config;

import com.zeroone.star.project.exception.EhResultWrapper;
import com.zeroone.star.project.vo.JsonVO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * <p>
 * 描述：初始化自定义组件
 * </p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Configuration
@ComponentScan({
        "com.zeroone.star.project.config.swagger",
        "com.zeroone.star.project.exception",
        "com.zeroone.star.project.components.jwt",
        "com.zeroone.star.project.components.user",
        // 车辆导出依赖公共 Excel 组件
        "com.zeroone.star.project.components.excel"
})
public class ComponentInit {

    @Bean
    public EhResultWrapper ehResultWrapper() {
        return JsonVO::create;
    }
}
