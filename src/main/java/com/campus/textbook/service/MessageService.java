package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.entity.Message;
import com.campus.textbook.mapper.MessageMapper;
import com.campus.textbook.vo.MessageVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 站内消息服务。
 */
@Service
public class MessageService {

    private final MessageMapper messageMapper;

    public MessageService(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    /** 发送一条站内消息 */
    public void send(Long receiverId, Long senderId, String type, String title,
                     String content, String refType, Long refId) {
        if (receiverId == null) {
            return;
        }
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setSenderId(senderId);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setRefType(refType);
        message.setRefId(refId);
        message.setIsRead(0);
        message.setIsDeleted(0);
        messageMapper.insert(message);
    }

    /** 我的消息分页 */
    public PageResult<MessageVO> page(Long userId, String type, int page, int size) {
        Page<MessageVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<MessageVO> result = messageMapper.pageByReceiver(p, userId, blankToNull(type));
        return PageResult.of(result);
    }

    /** 未读消息数 */
    public int unreadCount(Long userId) {
        if (userId == null) {
            return 0;
        }
        return messageMapper.countUnread(userId);
    }

    /** 标记单条已读 */
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long userId, Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null || !userId.equals(message.getReceiverId())) {
            throw new BusinessException("消息不存在");
        }
        if (message.getIsRead() != null && message.getIsRead() == 1) {
            return;
        }
        message.setIsRead(1);
        messageMapper.updateById(message);
    }

    /** 全部标记已读 */
    @Transactional(rollbackFor = Exception.class)
    public int markAllRead(Long userId) {
        return messageMapper.markAllRead(userId);
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
