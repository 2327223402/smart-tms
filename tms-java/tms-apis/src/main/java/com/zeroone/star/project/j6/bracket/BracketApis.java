package com.zeroone.star.project.j6.bracket;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.bracket.BracketDetailDTO;
import com.zeroone.star.project.query.bracket.BracketQueryForm;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.bracket.BracketVO;
import jakarta.validation.Valid;

/**
 * <p>
 * 描述：挂车查询接口定义（契约层）
 * <p>
 * 为什么放在 tms-apis 而不写在 Controller 里：
 * 1. 这里只声明"方法签名"，不关心怎么实现，任何模块（网关、其它微服务）都能依赖本模块拿到方法定义；
 * 2. 名称与返回类型一旦定死，实现类（Controller）必须严格照做，编译期就能发现不一致；
 * 3. 前端/其它服务只看 tms-apis，不需要依赖 tms-j6-trailer 的实现。
 * </p>
 *
 * @author 岛
 * @version 1.0.0
 */
public interface BracketApis {

    /**
     * 分页查询挂车列表（条件 + 分页）
     * <p>
     * 注意：契约层与实现类的参数校验注解必须完全一致。Controller 用
     * {@code @Validated} 开启方法级校验后，Hibernate Validator 会比对“接口方法”与
     * “实现方法”的参数约束配置，两侧不一致会抛 HV000151（服务器错误）。
     * 因此这里的 {@code @Valid} 不能省略，也不能在实现类上额外新增/删减校验注解。
     * </p>
     * @param form 查询条件（含 pageIndex、pageSize 两个分页参数）
     * @return 分页结果：PageDTO 里含 total、pages、rows（当前页数据）
     */
    JsonVO<PageDTO<BracketVO>> queryPage(@Valid BracketQueryForm form);

    /**
     * 查询挂车详情（含证件信息）
     * @param bracketId 挂车主键
     * @return 单条详情数据
     */
    JsonVO<BracketDetailDTO> queryDetail(Long bracketId);
}
