package com.example.mapper;

import com.example.entity.Post;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {
    
    @Insert("INSERT INTO post (user_id, title, content, create_time, update_time, reply_count, status) " +
            "VALUES (#{userId}, #{title}, #{content}, #{createTime}, #{updateTime}, #{replyCount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Post post);
    
    @Select("SELECT p.*, u.name as userName FROM post p " +
            "LEFT JOIN user u ON p.user_id = u.id " +
            "WHERE p.status = 1 ORDER BY p.create_time DESC")
    List<Post> selectAll();
    
    @Select("SELECT p.*, u.name as userName FROM post p " +
            "LEFT JOIN user u ON p.user_id = u.id " +
            "WHERE p.id = #{id} AND p.status = 1")
    Post selectById(Integer id);
    
    @Update("UPDATE post SET reply_count = reply_count + 1 WHERE id = #{id}")
    int incrementReplyCount(Integer id);
    
    @Update("UPDATE post SET status = 0 WHERE id = #{id}")
    int deleteById(Integer id);

    List<Post> selectList(@Param("post") Post post);
} 