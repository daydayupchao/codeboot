package jnpf.model.email;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class EmailInfoModel {
    private String fileId;
    private String fileName;
    private String fileSize;
    private String fileTime;
    private String fileState;
}
