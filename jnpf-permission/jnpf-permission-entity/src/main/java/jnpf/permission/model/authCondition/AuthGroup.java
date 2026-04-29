package jnpf.permission.model.authCondition;

import jnpf.emnus.SearchMethodEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthGroup {
    private String logic = SearchMethodEnum.And.getSymbol();
    private List<AuthItem> groups;
}
