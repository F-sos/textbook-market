package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.Report;
import com.campus.textbook.vo.ReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 举报 Mapper。
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {

    /** 我提交的举报 */
    IPage<ReportVO> pageByReporter(IPage<ReportVO> page, @Param("reporterId") Long reporterId);

    /** 后台举报列表 */
    IPage<ReportVO> pageAll(IPage<ReportVO> page, @Param("status") String status);
}
