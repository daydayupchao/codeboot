package jnpf.base.mapper;

import jnpf.base.mapper.SuperMapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import jnpf.base.entity.InterfaceOauthEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 接口认证
 *
 * @author JNPF开发平台组
 * @version V3.4.2
 * @copyright 引迈信息技术有限公司
 * @date 2022/6/8 9:51
 */
@Mapper
public interface InterfaceOauthMapper extends SuperMapper<InterfaceOauthEntity> {
}
