package jnpf.flowable.model.template;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class TemplateUseNumVo extends TemplatePageVo{
    @Schema(description = "使用次数")
    private String useNum;
}
