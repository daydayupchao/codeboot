package jnpf.engine.model.flowbefore;

import jnpf.engine.entity.*;
import lombok.Data;

import java.util.List;

/**
 * @author JNPF开发平台组
 * @version V3.1.0
 * @copyright 引迈信息技术有限公司
 * @date 2022/3/1 9:17
 */
@Data
public class FlowUserListModel {

    private List<String> allUserIdList;

    private FlowTaskEntity flowTask;

    private List<FlowTaskOperatorEntity> operatorList;

//    private List<FlowOperatorUserEntity> operatorUserList;

    private List<FlowTaskCirculateEntity> circulateList;

    private List<FlowTaskOperatorRecordEntity> operatorRecordList;

}
