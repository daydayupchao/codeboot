package jnpf.integrate.util;

import jnpf.base.UserInfo;
import jnpf.base.model.OnlineImport.VisualdevModelDataInfoVO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：JNPF开发平台组
 * @version: V3.1.0
 * @copyright 引迈信息技术有限公司
 * @date ：2024/7/13 上午9:44
 */
@Data
public class IntegrateHttpModel {
    private String id;
    public UserInfo userInfo;
    private List<VisualdevModelDataInfoVO> dataInfoVOList = new ArrayList<>();
}
