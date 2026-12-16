package cn.wszhu.util;

import cn.wszhu.enums.BizCodeEnum;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "统一响应结果")
public class JsonData {
    /**
     * 状态码 0 表示成功
     */
    @Schema(description = "状态码，0 表示成功", example = "0")
    private Integer code;
    /**
     * 数据
     */
    @Schema(description = "数据")
    private Object data;
    /**
     * 描述
     */
    @Schema(description = "描述信息")
    private String msg;
    /**
     * 获取远程调⽤数据
     *
     * @param typeReference
     * @param <T>
     * @return
     */
    public <T> T getData(Class<T> typeReference){
        return JSON.parseObject(JSON.toJSONString(data),typeReference);
    }
    /**
     * 成功，不传⼊数据
     * @return
     */
    public static JsonData buildSuccess() {
        return new JsonData(0, null, null);
    }

    /**
     * 成功，传⼊数据
     * @param data
     * @return
     */
    public static JsonData buildSuccess(Object data) {
        return new JsonData(0, data, null);
    }
    /**
     * 失败，传⼊描述信息
     * @param msg
     * @return
     */
    public static JsonData buildError(String msg) {
        return new JsonData(-1, null, msg);
    }
    /**
     * ⾃定义状态码和错误信息
     * @param code
     * @param msg
     * @return
     */
    public static JsonData buildCodeAndMsg(int code, String msg) {
        return new JsonData(code, null, msg);
    }
    /**
     * ⾃定义状态码和错误信息
     * @param codeEnum
     * @return
     */
    public static JsonData buildResult(BizCodeEnum codeEnum){
        return JsonData.buildCodeAndMsg(codeEnum.getCode(),codeEnum.getMessage());
    }
    @Schema(hidden = true)
    public boolean isSuccess(){
        return code == 0;
    }
}