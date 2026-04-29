package jnpf.model.tableexample.postil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PostilModel {
    private String userId;
    private String text;
    private String creatorTime;
}
