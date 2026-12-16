package cn.wszhu.mapper;

import cn.wszhu.model.AccountFileDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户文件表 Mapper 接口
 * </p>
 *
 * @author mason
 * @since 2026-12-15
 */
public interface AccountFileMapper extends BaseMapper<AccountFileDO> {
    void insertFileBatch(@Param("newAccountFileDOList") List<AccountFileDO> newAccountFileDOList);
}
