package jnpf.permission.model.action;

import jnpf.base.Pagination;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ActionPagination extends Pagination {
    private String keyword;
//    private String actionName;
//    private String actionEncode;
    private Integer type;
//    private String actionDescription;



}
