package jnpf.base.model.portalManage;


import io.swagger.v3.oas.annotations.media.Schema;
import jnpf.base.Pagination;
import lombok.Data;

/**
 *
 * @author JNPF开发平台组
 * @version V3.1.0
 * @copyright 引迈信息技术有限公司（https://www.jnpfsoft.com）
 * @date 2020-10-21 14:23:30
 */
@Data
@Schema(description = "查询条件")
public class PortalPagination extends Pagination {
	/**
	 * 分类
	 */
	@Schema(description = "分类（字典）")
	private String category;

	/**
	 * 类型(0-门户设计,1-配置路径)
	 */
	@Schema(description = "类型(0-门户设计,1-配置路径)")
	private Integer type;
}
