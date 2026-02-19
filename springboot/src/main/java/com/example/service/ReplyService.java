package com.example.service;

import com.example.entity.Reply;
import com.example.mapper.ReplyMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class ReplyService {
    
    @Resource
    private ReplyMapper replyMapper;
    
    @Resource
    private PostService postService;
    
    @Transactional
    public void createReply(Reply reply) {
        reply.setCreateTime(new Date());
        reply.setStatus(1);
        replyMapper.insert(reply);
        
        // 如果是主回复（不是楼中楼回复），增加帖子回复数
        if (reply.getParentId() == null) {
            postService.incrementReplyCount(reply.getPostId());
        }
    }
    
    public List<Reply> getRepliesByPostId(Integer postId) {
        // 获取主回复列表
        List<Reply> replies = replyMapper.selectByPostId(postId);
        
        // 获取每个主回复的子回复
        for (Reply reply : replies) {
            List<Reply> children = replyMapper.selectByParentId(reply.getId());
            reply.setChildren(children);
        }
        
        return replies;
    }
    
    public void deleteReply(Integer id) {
        replyMapper.deleteById(id);
    }
} 