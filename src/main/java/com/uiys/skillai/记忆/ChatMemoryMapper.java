package com.uiys.skillai.记忆;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.uiys.skillai.entity.ChatMemoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatMemoryMapper extends BaseMapper<ChatMemoryEntity> {
    // 查询全部（按时间正序）
    @Select("SELECT * FROM chat_memory WHERE conversation_id = #{conversationId} ORDER BY id ASC")
    List<ChatMemoryEntity> findByConversationId(@Param("conversationId") String conversationId);

    // 查询最近 lastN 条（按时间倒序）
    @Select("SELECT * FROM chat_memory WHERE conversation_id = #{conversationId} ORDER BY id DESC LIMIT #{lastN}")
    List<ChatMemoryEntity> findLastNByConversationId(@Param("conversationId") String conversationId, @Param("lastN") int lastN);
}