package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 文件上传结果。
 */
@Getter
@Setter
public class FileUploadVO {

    /** 持久访问地址，私有文件返回需鉴权的下载路径，最多 512 个字符。 */
    private String fileUrl;

    /** 访问范围，public 公开，private 需鉴权。 */
    private String visibility;

    /** 文件存储标识。 */
    private String fileId;
}
