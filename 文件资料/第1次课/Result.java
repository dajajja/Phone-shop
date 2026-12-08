
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor //生成无参构造
@AllArgsConstructor //生成全参构造
public class Result<T> {
    //状态码常量（避免魔术数字）
    public static final int CODE_SUCCESS = 200; //成功
    public static final int CODE_ERROR = 400; //失败

    private Integer code; //状态码(如 200 代表成功；400 代表失败)
    private String msg; //提示信息
    private T data; //响应数据（泛型）
    //成功响应（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS,"success",data);
    }
    //成功响应（无数据）
    public static Result<Void> success() {
        return new Result<>(CODE_SUCCESS,"success",null);
    }
    //错误响应
    public static <T> Result<T> error(String msg){
        return new Result<>(CODE_ERROR,msg,null);
    }
    //错误响应（自定义状态码）
    public static <T> Result<T> error(Integer code, String msg){
        return new Result<>(code,msg,null);
    }
}
