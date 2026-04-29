package jnpf.engine.model.flowtask;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jnpf.base.PaginationTime;
import lombok.Data;

/**
 * @author JNPF开发平台组
 * @version V3.1.0
 * @copyright 引迈信息技术有限公司
 * @date 2021/3/15 9:17
 */
@Data
public class PaginationFlowTask extends PaginationTime {
    @Schema(description = "所属流程")
    private String templateId;
    @Schema(description = "所属名称")
    private String flowId;
    @Schema(description = "所属分类")
    private String flowCategory;
    @Schema(description = "用户主键")
    private String creatorUserId;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "编码")
    private String nodeCode;
    @Schema(description = "紧急程度")
    private Integer flowUrgent;
    @JsonIgnore
    private Boolean delegateType = false;
    @JsonIgnore
    private String userId;
    @JsonIgnore
    private Integer isBatch;
}
