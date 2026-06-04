package com.coldclothes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.dto.ApplicationDTO;
import com.coldclothes.dto.AuditDTO;
import com.coldclothes.entity.Application;
import com.coldclothes.entity.Batch;
import com.coldclothes.entity.Student;
import com.coldclothes.mapper.ApplicationMapper;
import com.coldclothes.mapper.BatchMapper;
import com.coldclothes.mapper.StudentMapper;
import com.coldclothes.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationMapper applicationMapper;
    private final BatchMapper batchMapper;
    private final StudentMapper studentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(ApplicationDTO dto, Long studentId) {
        Batch batch = batchMapper.selectById(dto.getBatchId());
        if (batch == null) throw new RuntimeException("批次不存在");
        if (batch.getStatus() != 1) throw new RuntimeException("批次未在进行中，无法申请");
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(batch.getApplyStartTime()) || now.isAfter(batch.getApplyEndTime()))
            throw new RuntimeException("不在申请时间范围内");

        LambdaQueryWrapper<Application> qw = new LambdaQueryWrapper<>();
        qw.eq(Application::getBatchId, dto.getBatchId())
          .eq(Application::getStudentId, studentId)
          .eq(Application::getDeleted, 0);
        if (applicationMapper.selectCount(qw) > 0)
            throw new RuntimeException("您已申请过该批次，不能重复申请");

        Student student = studentMapper.selectById(studentId);
        if (student == null) throw new RuntimeException("学生信息不存在");

        boolean isNewStudent = false;
        if (batch.getAcademicYear() != null && student.getGrade() != null) {
            String startYear = batch.getAcademicYear().split("-")[0];
            isNewStudent = student.getGrade().equals(startYear);
        }
        if (!isNewStudent && !StringUtils.hasText(dto.getReason()))
            throw new RuntimeException("非新生必须填写申请理由");

        Application application = new Application();
        application.setBatchId(dto.getBatchId());
        application.setStudentId(studentId);
        application.setStudentNo(student.getStudentNo());
        application.setStudentName(student.getName());
        application.setCollegeId(student.getCollegeId());
        application.setCollegeName(student.getCollegeName());
        application.setGrade(student.getGrade());
        application.setClassName(student.getClassName());
        application.setGender(student.getGender());
        application.setDifficultyLevel(student.getDifficultyLevel());
        application.setReason(dto.getReason());
        application.setCounselorStatus(0);
        application.setCollegeStatus(0);
        application.setSchoolStatus(0);
        application.setFinalStatus(0);
        application.setIsNotified(0);
        applicationMapper.insert(application);
        log.info("学生申请成功: studentId={}, batchId={}", studentId, dto.getBatchId());
    }

    @Override
    public Application getApplicationDetail(Long id) {
        Application application = applicationMapper.selectById(id);
        if (application == null) throw new RuntimeException("申请记录不存在");
        return application;
    }

    @Override
    public Page<Application> getApplicationPage(int pageNum, int pageSize, Long batchId,
                                                Long collegeId, Integer status, String keyword) {
        Page<Application> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        if (batchId != null) wrapper.eq(Application::getBatchId, batchId);
        if (collegeId != null) wrapper.eq(Application::getCollegeId, collegeId);
        if (status != null) wrapper.eq(Application::getFinalStatus, status);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Application::getStudentNo, keyword)
                             .or().like(Application::getStudentName, keyword));
        }
        wrapper.orderByDesc(Application::getCreateTime);
        return applicationMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void counselorAudit(AuditDTO dto, Long counselorId) {
        for (Long applicationId : dto.getApplicationIds()) {
            Application app = applicationMapper.selectById(applicationId);
            if (app == null) throw new RuntimeException("申请记录不存在: " + applicationId);
            if (app.getCounselorStatus() != 0) throw new RuntimeException("该申请已经审核过了");
            app.setCounselorStatus(dto.getStatus());
            app.setCounselorRemark(dto.getRemark());
            app.setCounselorTime(LocalDateTime.now());
            app.setCounselorId(counselorId);
            if (dto.getStatus() == 1) app.setFinalStatus(1);
            else if (dto.getStatus() == 2) app.setFinalStatus(4);
            applicationMapper.updateById(app);
        }
        log.info("辅导员审核完成: count={}, status={}", dto.getApplicationIds().size(), dto.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collegeAudit(AuditDTO dto, Long collegeUserId) {
        for (Long applicationId : dto.getApplicationIds()) {
            Application app = applicationMapper.selectById(applicationId);
            if (app == null) throw new RuntimeException("申请记录不存在: " + applicationId);
            if (app.getCounselorStatus() != 1) throw new RuntimeException("辅导员尚未审核通过，无法进行学院审核");
            if (app.getCollegeStatus() != 0) throw new RuntimeException("该申请已经学院审核过了");
            app.setCollegeStatus(dto.getStatus());
            app.setCollegeRemark(dto.getRemark());
            app.setCollegeTime(LocalDateTime.now());
            app.setCollegeIdAudit(collegeUserId);
            if (dto.getStatus() == 1) app.setFinalStatus(2);
            else if (dto.getStatus() == 2) app.setFinalStatus(4);
            applicationMapper.updateById(app);
        }
        log.info("学院审核完成: count={}, status={}", dto.getApplicationIds().size(), dto.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void schoolAudit(AuditDTO dto, Long schoolUserId) {
        for (Long applicationId : dto.getApplicationIds()) {
            Application app = applicationMapper.selectById(applicationId);
            if (app == null) throw new RuntimeException("申请记录不存在: " + applicationId);
            if (app.getCollegeStatus() != 1) throw new RuntimeException("学院尚未审核通过，无法进行学校审核");
            if (app.getSchoolStatus() != 0) throw new RuntimeException("该申请已经学校审核过了");
            app.setSchoolStatus(dto.getStatus());
            app.setSchoolRemark(dto.getRemark());
            app.setSchoolTime(LocalDateTime.now());
            app.setSchoolId(schoolUserId);
            if (dto.getStatus() == 1) {
                app.setFinalStatus(3);
                app.setIsNotified(1);
            } else if (dto.getStatus() == 2) {
                app.setFinalStatus(4);
                app.setIsNotified(2);
            }
            applicationMapper.updateById(app);
        }
        log.info("学校审核完成(已推送通知): count={}, status={}", dto.getApplicationIds().size(), dto.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitToCollege(Long batchId, Long collegeId, Long counselorId) {
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Application::getBatchId, batchId)
               .eq(Application::getCollegeId, collegeId)
               .eq(Application::getDeleted, 0);
        List<Application> applications = applicationMapper.selectList(wrapper);
        for (Application app : applications) {
            if (app.getCounselorStatus() == 1 && app.getCollegeStatus() == 0) {
                app.setCollegeStatus(1);
                app.setFinalStatus(2);
                if (app.getCounselorTime() == null) {
                    app.setCounselorTime(LocalDateTime.now());
                    app.setCounselorId(counselorId);
                }
                applicationMapper.updateById(app);
            }
        }
        log.info("辅导员提交到学院完成（学院默认通过）: batchId={}, collegeId={}", batchId, collegeId);
    }

    @Override
    public Page<Application> getStudentApplications(Long studentId, int pageNum, int pageSize) {
        Page<Application> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Application::getStudentId, studentId)
               .eq(Application::getDeleted, 0)
               .orderByDesc(Application::getCreateTime);
        return applicationMapper.selectPage(page, wrapper);
    }

    @Override
    public Object getStatistics(Long batchId) {
        Map<String, Object> statistics = new HashMap<>();
        LambdaQueryWrapper<Application> tw = new LambdaQueryWrapper<>();
        tw.eq(Application::getBatchId, batchId).eq(Application::getDeleted, 0);
        statistics.put("total", applicationMapper.selectCount(tw));

        LambdaQueryWrapper<Application> pw = new LambdaQueryWrapper<>();
        pw.eq(Application::getBatchId, batchId).eq(Application::getDeleted, 0)
          .eq(Application::getFinalStatus, 3);
        statistics.put("approved", applicationMapper.selectCount(pw));

        LambdaQueryWrapper<Application> rw = new LambdaQueryWrapper<>();
        rw.eq(Application::getBatchId, batchId).eq(Application::getDeleted, 0)
          .eq(Application::getFinalStatus, 4);
        statistics.put("rejected", applicationMapper.selectCount(rw));

        LambdaQueryWrapper<Application> pdw = new LambdaQueryWrapper<>();
        pdw.eq(Application::getBatchId, batchId).eq(Application::getDeleted, 0)
           .ne(Application::getFinalStatus, 3).ne(Application::getFinalStatus, 4);
        statistics.put("pending", applicationMapper.selectCount(pdw));
        return statistics;
    }

    @Override
    public void exportApplications(Long batchId, HttpServletResponse response) {
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Application::getBatchId, batchId).eq(Application::getDeleted, 0)
               .orderByAsc(Application::getCollegeId).orderByAsc(Application::getStudentNo);
        List<Application> list = applicationMapper.selectList(wrapper);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("申请明细表");
            String[] headers = {"学号", "姓名", "性别", "学院", "年级", "班级", "困难等级", "申请理由",
                    "辅导员审核", "辅导员意见", "学院审核", "学院意见", "学校审核", "学校意见", "最终结果", "申请时间"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            String[] statusText = {"待审核", "待学院审核", "待学校审核", "通过", "不通过"};
            for (int i = 0; i < list.size(); i++) {
                Application app = list.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(app.getStudentNo());
                row.createCell(1).setCellValue(app.getStudentName());
                row.createCell(2).setCellValue(app.getGender() == 1 ? "男" : "女");
                row.createCell(3).setCellValue(app.getCollegeName());
                row.createCell(4).setCellValue(app.getGrade());
                row.createCell(5).setCellValue(app.getClassName());
                row.createCell(6).setCellValue(app.getDifficultyLevel());
                row.createCell(7).setCellValue(app.getReason() == null ? "" : app.getReason());
                row.createCell(8).setCellValue(counselorText(app.getCounselorStatus()));
                row.createCell(9).setCellValue(app.getCounselorRemark() == null ? "" : app.getCounselorRemark());
                row.createCell(10).setCellValue(collegeText(app.getCollegeStatus()));
                row.createCell(11).setCellValue(app.getCollegeRemark() == null ? "" : app.getCollegeRemark());
                row.createCell(12).setCellValue(schoolText(app.getSchoolStatus()));
                row.createCell(13).setCellValue(app.getSchoolRemark() == null ? "" : app.getSchoolRemark());
                int fs = app.getFinalStatus();
                row.createCell(14).setCellValue(fs >= 0 && fs <= 4 ? statusText[fs] : "未知");
                row.createCell(15).setCellValue(app.getCreateTime() == null ? "" : app.getCreateTime().toString());
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode("申请明细表.xlsx", "UTF-8"));
            OutputStream os = response.getOutputStream();
            workbook.write(os);
            os.flush();
        } catch (Exception e) {
            log.error("导出申请明细失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public void exportSummary(Long batchId, HttpServletResponse response) {
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Application::getBatchId, batchId).eq(Application::getDeleted, 0)
               .eq(Application::getFinalStatus, 3);
        List<Application> list = applicationMapper.selectList(wrapper);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("最终审核汇总表");
            String[] headers = {"学号", "姓名", "性别", "学院", "年级", "班级", "困难等级", "审核结果", "审核时间"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            for (int i = 0; i < list.size(); i++) {
                Application app = list.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(app.getStudentNo());
                row.createCell(1).setCellValue(app.getStudentName());
                row.createCell(2).setCellValue(app.getGender() == 1 ? "男" : "女");
                row.createCell(3).setCellValue(app.getCollegeName());
                row.createCell(4).setCellValue(app.getGrade());
                row.createCell(5).setCellValue(app.getClassName());
                row.createCell(6).setCellValue(app.getDifficultyLevel());
                row.createCell(7).setCellValue("通过");
                row.createCell(8).setCellValue(app.getSchoolTime() == null ? "" : app.getSchoolTime().toString());
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode("审核汇总表.xlsx", "UTF-8"));
            OutputStream os = response.getOutputStream();
            workbook.write(os);
            os.flush();
        } catch (Exception e) {
            log.error("导出汇总表失败", e);
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    private String counselorText(Integer s) { return s == null ? "" : s == 1 ? "通过" : s == 2 ? "不通过" : "待审核"; }
    private String collegeText(Integer s) { return s == null ? "" : s == 1 ? "通过" : s == 2 ? "不通过" : "待审核"; }
    private String schoolText(Integer s) { return s == null ? "" : s == 1 ? "通过" : s == 2 ? "不通过" : "待审核"; }
}
