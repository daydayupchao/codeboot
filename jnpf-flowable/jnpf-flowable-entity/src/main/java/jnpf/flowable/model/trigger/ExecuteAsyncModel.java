package jnpf.flowable.model.trigger;

import jnpf.flowable.entity.OperatorEntity;
import jnpf.flowable.entity.TaskEntity;
import jnpf.flowable.model.task.FlowModel;
import jnpf.flowable.model.util.SystemAuditModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 类的描述
 *
 * @author JNPF@YinMai Info. Co., Ltd
 * @version 5.0.x
 * @since 2024/11/7 16:31
 */
@Data
public class ExecuteAsyncModel {
    private ExecuteModel model;
    private Boolean sync = false;
    private List<OperatorEntity> operatorList = new ArrayList<>();
    private List<TaskEntity> subTaskList = new ArrayList<>();
    private List<SystemAuditModel> systemList = new ArrayList<>();
    private FlowModel flowModel;
}
