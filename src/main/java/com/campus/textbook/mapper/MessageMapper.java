package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.Message;
import com.campus.textbook.vo.MessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 站内消息 Mapper。
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /** 我的消息分页 */
    IPage<MessageVO> pageByReceiver(IPage<MessageVO> page,
                                    @Param("receiverId") Long receiverId,
                                    @Param("type") String type);

    /** 未读消息数 */
    int countUnread(@Param("receiverId") Long receiverId);

    /** 全部标记为已读 */
    int markAllRead(@Param("receiverId") Long receiverId);
}
