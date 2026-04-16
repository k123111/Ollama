package com.zhang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhang.bean.ChatRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 聊天记录Mapper接口
 * 继承BaseMapper后，自动拥有以下方法：
 * - insert(T entity) - 插入
 * - deleteById(Serializable id) - 根据ID删除
 * - updateById(T entity) - 根据ID更新
 * - selectById(Serializable id) - 根据ID查询
 * - selectList(Wrapper<T> queryWrapper) - 条件查询列表
 * - selectPage(Page<T> page, Wrapper<T> queryWrapper) - 分页查询
 */
@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord>{
    
    /**
     * 根据用户ID查询聊天记录列表（自定义方法）
     * @param familyMember 家庭成员/用户名
     * @return 聊天记录列表
     */
    List<ChatRecord> selectByFamilyMember(@Param("familyMember") String familyMember);
}
