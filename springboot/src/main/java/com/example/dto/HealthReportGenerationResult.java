package com.example.dto;

import com.example.entity.Appointment;
import lombok.Data;

import java.util.List;

/**
 * 封装健康报告生成流程的结果
 */
@Data
public class HealthReportGenerationResult {

    /**
     * 业务提示信息
     */
    private String message;

    /**
     * 生成的报告ID
     */
    private Integer reportId;

    /**
     * AI 生成的报告内容摘要
     */
    private String reportContent;

    /**
     * 是否检测到异常
     */
    private boolean anomalyDetected;

    /**
     * 异常详情
     */
    private List<String> anomalies;

    /**
     * 系统自动创建的挂号信息
     */
    private Appointment autoAppointment;

    /**
     * 是否触发了一键求助（邮件通知）
     */
    private boolean helpTriggered;

    /**
     * 求助状态提示
     */
    private String helpMessage;
}

