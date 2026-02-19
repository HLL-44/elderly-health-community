package com.example.mapper;

import com.example.entity.Reply;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReplyMapper {
    
    @Insert("INSERT INTO reply (post_id, user_id, content, create_time, parent_id, status) " +
            "VALUES (#{postId}, #{userId}, #{content}, #{createTime}, #{parentId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Reply reply);
    
    @Select("SELECT r.*, u.name as userName FROM reply r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.post_id = #{postId} AND r.parent_id IS NULL AND r.status = 1 " +
            "ORDER BY r.create_time")
    List<Reply> selectByPostId(Integer postId);
    
    @Select("SELECT r.*, u.name as userName FROM reply r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.parent_id = #{parentId} AND r.status = 1 " +
            "ORDER BY r.create_time")
    List<Reply> selectByParentId(Integer parentId);
    
    @Update("UPDATE reply SET status = 0 WHERE id = #{id}")
    int deleteById(Integer id);
} 