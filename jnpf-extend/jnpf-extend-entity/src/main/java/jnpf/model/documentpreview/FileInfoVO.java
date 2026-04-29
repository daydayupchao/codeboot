package jnpf.model.documentpreview;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class FileInfoVO {

    private String fileName;
    private String filePath;
}
