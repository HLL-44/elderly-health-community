package com.example.service;

import com.example.dto.HealthReportGenerationResult;
import com.example.entity.Appointment;
import com.example.entity.HealthRecord;
import com.example.entity.HealthReport;
import com.example.entity.User;
import com.example.mapper.AppointmentMapper;
import com.example.mapper.HealthRecordMapper;
import com.example.mapper.HealthReportMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class HealthReportService {

    @Resource
    private HealthReportMapper healthReportMapper;

    @Resource
    private HealthRecordMapper healthRecordMapper;

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${health.auto-appointment.org-id:1}")
    private Integer defaultOrgId;

    @Value("${health.auto-appointment.service-type:门诊}")
    private String defaultServiceType;

    @Value("${health.auto-appointment.lead-hours:2}")
    private long defaultLeadHours;

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RestTemplate restTemplate = new RestTemplate();

    @Resource
    private AppointmentMapper appointmentMapper;

    @Resource
    private EmailService emailService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private HealthReportJobManager jobManager;

    @Async("healthReportExecutor")
    public void generateReportAsync(Integer userId, String jobId) {
        try {
            jobManager.markRunning(jobId);
            HealthReportGenerationResult result = generateReportInternal(userId);
            jobManager.markSuccess(jobId, result);
        } catch (Exception e) {
            jobManager.markFailed(jobId, e.getMessage());
        }
    }

    private HealthReportGenerationResult generateReportInternal(Integer userId) {
        HealthReportGenerationResult generationResult = new HealthReportGenerationResult();
        generationResult.setMessage("暂无健康数据，无法生成报告");

        try {
            // 获取用户最近的健康记录
            List<HealthRecord> records = healthRecordMapper.selectByUserId(userId);
            if (records.isEmpty()) {
                return generationResult;
            }

            AnomalyEvaluation anomalyEvaluation = evaluateAnomalies(records);

            // 构建提示信息
            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下健康数据生成一份健康分析报告，包括健康状况评估和建议：\n\n");
            
            for (HealthRecord record : records) {
                prompt.append(String.format(
                    "记录时间：%s\n血压：%d/%d mmHg\n血糖：%.1f mmol/L\n心率：%d 次/分\n备注：%s\n\n",
                    record.getRecordTime(),
                    record.getBloodPressureHigh(),
                    record.getBloodPressureLow(),
                    record.getBloodSugar(),
                    record.getHeartRate(),
                    record.getNote()
                ));
            }

            // 调用DeepSeek API
            String url = "https://api.deepseek.com/v1/chat/completions";
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            
            // 设置请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            requestBody.put("messages", List.of(
                Map.of("role", "system", "content", "你是一个专业的健康顾问，请用简单易懂的语言分析健康数据并给出建议。"),
                Map.of("role", "user", "content", prompt.toString())
            ));
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);
            
            // 创建请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            System.out.println("发送请求到DeepSeek API...");
            System.out.println("请求URL: " + url);
            System.out.println("请求体: " + requestBody);

            // 发送请求并获取响应
            ResponseEntity<Map> responseEntity = restTemplate.postForEntity(url, requestEntity, Map.class);
            
            System.out.println("收到响应状态码: " + responseEntity.getStatusCode());
            System.out.println("响应体: " + responseEntity.getBody());

            Map<String, Object> response = responseEntity.getBody();
            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    if (message != null && message.containsKey("content")) {
                        String reportContent = (String) message.get("content");
                        
                        // 创建新的健康报告对象
                        HealthReport report = new HealthReport();
                        report.setUserId(userId);
                        report.setReportContent(reportContent);
                        report.setRecordTime(new Date());
                        
                        // 保存到数据库
                        healthReportMapper.insert(report);

                        generationResult.setReportId(report.getId());
                        generationResult.setReportContent(reportContent);
                        generationResult.setMessage("报告生成成功");

                        if (anomalyEvaluation.hasCriticalAnomaly()) {
                            generationResult.setAnomalyDetected(true);
                            generationResult.setAnomalies(anomalyEvaluation.getMessages());

                            Appointment autoAppointment = createAutoAppointment(userId, anomalyEvaluation);
                            generationResult.setAutoAppointment(autoAppointment);

                            HelpResult helpResult = triggerEmergencyHelp(userId, anomalyEvaluation);
                            generationResult.setHelpTriggered(helpResult.success());
                            generationResult.setHelpMessage(helpResult.message());
                        }
                        
                        return generationResult;
                    }
                }
            }
            generationResult.setMessage("无法解析AI响应");
            return generationResult;
        } catch (Exception e) {
            e.printStackTrace();
            generationResult.setMessage("生成报告时发生错误：" + e.getMessage());
            return generationResult;
        }
    }

    public void saveReport(HealthReport report) {
        healthReportMapper.insert(report);
    }

    public HealthReport getLatestReport(Integer userId) {
        return healthReportMapper.selectLatestByUserId(userId);
    }

    public List<HealthReport> getAllReports(Integer userId) {
        return healthReportMapper.selectByUserId(userId);
    }

    /**
     * 分页查询健康报告
     */
    public PageInfo<HealthReport> selectPage(HealthReport healthReport, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<HealthReport> list = healthReportMapper.selectList(healthReport);
        return new PageInfo<>(list);
    }

    /**
     * 评估最新健康数据是否存在异常
     */
    private AnomalyEvaluation evaluateAnomalies(List<HealthRecord> records) {
        if (records.isEmpty()) {
            return AnomalyEvaluation.noAnomaly();
        }

        Optional<HealthRecord> latestOptional = records.stream()
                .filter(Objects::nonNull)
                .max(Comparator.comparing(HealthRecord::getRecordTime, Comparator.nullsLast(Comparator.naturalOrder())));

        HealthRecord latestRecord = latestOptional.orElse(records.get(0));
        List<String> messages = new ArrayList<>();
        boolean critical = false;

        if (latestRecord.getBloodPressureHigh() != null) {
            int systolic = latestRecord.getBloodPressureHigh();
            if (systolic >= 180) {
                messages.add("收缩压达到 " + systolic + " mmHg（属于高危高血压）");
                critical = true;
            } else if (systolic <= 85) {
                messages.add("收缩压仅 " + systolic + " mmHg（严重低血压）");
                critical = true;
            }
        }

        if (latestRecord.getBloodPressureLow() != null) {
            int diastolic = latestRecord.getBloodPressureLow();
            if (diastolic >= 120) {
                messages.add("舒张压达到 " + diastolic + " mmHg（严重高血压）");
                critical = true;
            } else if (diastolic <= 50) {
                messages.add("舒张压仅 " + diastolic + " mmHg（严重低血压）");
                critical = true;
            }
        }

        if (latestRecord.getBloodSugar() != null) {
            BigDecimal sugar = latestRecord.getBloodSugar();
            if (sugar.compareTo(BigDecimal.valueOf(15)) >= 0) {
                messages.add("血糖高达 " + sugar + " mmol/L（危急高血糖）");
                critical = true;
            } else if (sugar.compareTo(BigDecimal.valueOf(3.0)) <= 0) {
                messages.add("血糖低至 " + sugar + " mmol/L（严重低血糖）");
                critical = true;
            }
        }

        if (latestRecord.getHeartRate() != null) {
            int heartRate = latestRecord.getHeartRate();
            if (heartRate >= 130) {
                messages.add("心率达到 " + heartRate + " 次/分（严重心动过速）");
                critical = true;
            } else if (heartRate <= 45) {
                messages.add("心率仅 " + heartRate + " 次/分（严重心动过缓）");
                critical = true;
            }
        }

        return new AnomalyEvaluation(critical, messages, latestRecord);
    }

    /**
     * 根据异常信息自动创建医院挂号
     */
    private Appointment createAutoAppointment(Integer userId, AnomalyEvaluation evaluation) {
        try {
            Appointment appointment = new Appointment();
            appointment.setUserId(userId);
            appointment.setOrgId(defaultOrgId);
            appointment.setServiceType(defaultServiceType);
            appointment.setStatus(0);
            appointment.setCreateTime(new Date());
            appointment.setAppointmentTime(Date.from(
                    LocalDateTime.now()
                            .plusHours(defaultLeadHours)
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
            ));

            String description = "[系统自动挂号] 健康数据异常："
                    + String.join("；", evaluation.getMessages());
            appointment.setDescription(description);

            appointmentMapper.insert(appointment);
            return appointment;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 触发一键求助，发送紧急邮件
     */
    private HelpResult triggerEmergencyHelp(Integer userId, AnomalyEvaluation evaluation) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return new HelpResult(false, "未找到用户信息，无法发送求助");
            }
            String userName = Optional.ofNullable(user.getName()).orElse(user.getUsername());
            String phone = user.getPhone();
            String address = user.getAddress();

            if (userName == null || phone == null || address == null) {
                return new HelpResult(false, "缺少联系方式，未能发送求助通知");
            }

            String detail = "检测到以下异常："
                    + String.join("；", evaluation.getMessages())
                    + "。最新记录时间：" + formatDate(evaluation.getLatestRecord().getRecordTime());

            emailService.sendEmergencyEmail(userName, phone, address, detail);
            return new HelpResult(true, "已向管理员发送紧急求助邮件");
        } catch (Exception e) {
            e.printStackTrace();
            return new HelpResult(false, "发送求助通知失败：" + e.getMessage());
        }
    }

    private record AnomalyEvaluation(boolean critical, List<String> messages, HealthRecord latestRecord) {
        static AnomalyEvaluation noAnomaly() {
            return new AnomalyEvaluation(false, List.of(), null);
        }

        boolean hasCriticalAnomaly() {
            return critical && messages != null && !messages.isEmpty();
        }

        List<String> getMessages() {
            return messages;
        }

        HealthRecord getLatestRecord() {
            return latestRecord;
        }
    }

    private record HelpResult(boolean success, String message) {}

    private String formatDate(Date date) {
        if (date == null) {
            return "--";
        }
        Instant instant = date.toInstant();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        return DATE_TIME_FORMATTER.format(localDateTime);
    }
} 