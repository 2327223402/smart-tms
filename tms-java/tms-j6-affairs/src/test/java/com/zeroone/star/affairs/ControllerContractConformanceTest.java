package com.zeroone.star.affairs;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <p>
 * 接口契约一致性测试：Controller 实现方法不得重定义接口方法的参数约束。
 * </p>
 * <p>
 * 背景：{@code tms-apis} 中的接口方法未标 {@code @Valid}、而实现方法标了
 * {@code @RequestBody @Valid} 时，Hibernate Validator 在构建方法元数据阶段会抛
 * {@code HV000151: A method overriding another method must not redefine the parameter
 * constraint configuration}，表现为接口整体不可用且排查成本高。
 * </p>
 * <p>
 * 该用例通过 {@code Validator#getConstraintsForClass} 触发同一套元数据构建逻辑，
 * 不需要启动 Spring 容器或连接数据库即可拦住此类回归。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
class ControllerContractConformanceTest {

    /**
     * Controller 所在包路径（类路径形式）
     */
    private static final String CONTROLLER_PATH = "com/zeroone/star/affairs/controller/";

    private static ValidatorFactory validatorFactory;

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    @DisplayName("Controller 实现类的参数约束与接口契约一致，不触发 HV000151")
    void controllersShouldNotRedeclareInterfaceConstraints() throws Exception {
        List<Class<?>> controllers = scanControllers();
        assertTrue(controllers.size() >= 5, "扫描到的 Controller 数量异常：" + controllers.size());
        assertTrue(controllers.stream().anyMatch(c -> "TrailerQueryController".equals(c.getSimpleName())),
                "未扫描到 TrailerQueryController，Controller 路径可能已调整");
        List<String> failures = new ArrayList<>();
        for (Class<?> controller : controllers) {
            try {
                validator.getConstraintsForClass(controller);
            } catch (RuntimeException e) {
                failures.add(controller.getSimpleName() + " -> " + e.getMessage());
            }
        }
        assertTrue(failures.isEmpty(), () -> "以下 Controller 重定义了接口方法的参数约束（HV000151），"
                + "接口方法需与实现方法的 @Valid/@NotNull 等注解保持一致：\n" + String.join("\n", failures));
    }

    /**
     * 扫描 {@code com.zeroone.star.affairs.controller} 及其子包下的 Controller 类。
     *
     * @return Controller 类列表（按类名排序）
     * @throws Exception 资源读取或类加载失败
     */
    private List<Class<?>> scanControllers() throws Exception {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath*:" + CONTROLLER_PATH + "**/*Controller.class");
        List<Class<?>> controllers = new ArrayList<>();
        for (Resource resource : resources) {
            String location = resource.getURL().toString();
            int start = location.indexOf(CONTROLLER_PATH);
            if (start < 0) {
                continue;
            }
            String className = location.substring(start, location.length() - ".class".length())
                    .replace('/', '.');
            controllers.add(Class.forName(className));
        }
        controllers.sort(Comparator.comparing(Class::getName));
        return controllers;
    }
}
