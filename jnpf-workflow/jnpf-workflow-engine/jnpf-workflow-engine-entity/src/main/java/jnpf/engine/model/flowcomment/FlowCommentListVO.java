package jnpf.engine.model.flowcomment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 版本: V3.1.0
 * 版权: 引迈信息技术有限公司
 * 作者： JNPF开发平台组
 */
@Data
public class FlowCommentListVO {

    @Schema(description = "附件")
    private String file;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "流程id")
    private String taskId;

    @Schema(description = "文本")
    private String text;

    @Schema(description = "创建人")
    private String creatorUserId;

    @Schema(description = "创建人")
    private String creatorUser;

    @Schema(description = "头像")
    private String creatorUserHeadIcon;

    @Schema(description = "创建时间")
    private Long creatorTime;

    //0-删除按钮隐藏 1-删除按钮显示 2-评论被删.
    @Schema(description = "是否删除显示")
    private Integer isDel;

    @Schema(description = "主键")
    private String id;

    @Schema(description = "回复用户")
    private String replyUser;

    @Schema(description = "回复内容")
    private String replyText;

}
