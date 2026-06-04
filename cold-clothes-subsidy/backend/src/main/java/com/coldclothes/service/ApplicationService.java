package com.coldclothes.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.dto.ApplicationDTO;
import com.coldclothes.dto.AuditDTO;
import com.coldclothes.entity.Application;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 申请Service接口
 */
public interface ApplicationService {

    void apply(ApplicationDTO dto, Long studentId);

    Application getApplicationDetail(Long id);

    Page<Application> getApplicationPage(int pageNum, int pageSize, Long batchId,
                                          Long collegeId, Integer status, String keyword);

    void counselorAudit(AuditDTO dto, Long counselorId);

    void collegeAudit(AuditDTO dto, Long collegeUserId);

    void schoolAudit(AuditDTO dto, Long schoolUserId);

    void submitToCollege(Long batchId, Long collegeId, Long counselorId);

    Page<Application> getStudentApplications(Long studentId, int pageNum, int pageSize);

    Object getStatistics(Long batchId);

    void exportApplications(Long batchId, HttpServletResponse response);

    void exportSummary(Long batchId, HttpServletResponse response);
}