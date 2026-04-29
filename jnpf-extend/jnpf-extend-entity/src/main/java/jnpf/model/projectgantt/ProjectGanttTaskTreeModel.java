package jnpf.model.projectgantt;

import jnpf.util.treeutil.SumTree;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ProjectGanttTaskTreeModel extends SumTree {
    private String fullName;
}
