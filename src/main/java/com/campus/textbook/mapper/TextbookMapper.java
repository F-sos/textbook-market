package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.dto.TextbookQueryDTO;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.vo.TextbookListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教材 Mapper。
 */
@Mapper
public interface TextbookMapper extends BaseMapper<Textbook> {

    /** 教材分页查询（联表带出卖家、类别、评分） */
    IPage<TextbookListVO> pageQuery(IPage<TextbookListVO> page, @Param("q") TextbookQueryDTO query);

    /** 详情页用：按条件取一批教材（相关推荐） */
    List<TextbookListVO> listRelated(@Param("categoryId") Long categoryId,
                                     @Param("excludeId") Long excludeId,
                                     @Param("limit") int limit);

    /** 浏览量 +1 */
    int incrementView(@Param("id") Long id);

    /** 某卖家的教材数量 */
    int countBySeller(@Param("sellerId") Long sellerId);

    /** 首页最新上架 */
    List<TextbookListVO> listLatest(@Param("limit") int limit);

    /** 首页热门教材 */
    List<TextbookListVO> listHot(@Param("limit") int limit);

    /** 按审核状态统计教材数 */
    long countByAuditStatus(@Param("auditStatus") String auditStatus);
}
