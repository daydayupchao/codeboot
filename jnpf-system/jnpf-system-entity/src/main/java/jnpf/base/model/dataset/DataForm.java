package jnpf.base.model.dataset;


import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DataForm {
    public List<DataSetInfo> list = new ArrayList<>();
    public String objectType;
    public String objectId;
}
