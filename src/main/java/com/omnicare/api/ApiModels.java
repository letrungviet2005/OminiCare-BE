package com.omnicare.api;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public final class ApiModels {
    private ApiModels() {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserDto(String id,String name,String email,String phone,String role,String avatar) {}
    public record AuthResponse(String token,String tokenType,Instant expiresAt,UserDto user) {}
    public record PageResponse<T>(List<T> data,long total,int page,int pageSize,int totalPages) {}
    public record ResidentDto(String id,String name,int age,String room,String avatar,String status,Instant lastActivity,Health healthMetrics) {}
    public record Health(int heartRate,String bloodPressure,int activity,int sleep) {}
    public record DashboardStats(int totalResidents,int activeAlerts,int camerasOnline,double avgResponseTime,int healthScore,List<Trend> trends) {}
    public record Trend(String label,double value,double change) {}
    public record ActivityData(String time,int residents,int alerts) {}
    public record HealthMetric(String time,int heartRate,int activity,int sleep) {}
    public record MonitoringFeed(String id,String cameraId,String cameraName,String status,Instant lastFrame,String currentActivity,int alerts) {}
    public record FamilySummary(String id,String name,String address,String phone,String email,String avatar,int members,int elderCount,int alertCount,Instant createdAt) {}
    public record Relative(String id,String name,String relation,String avatar,String phone,String email) {}
    public record ElderCompact(String id,String name,int age,String room,String avatar,String status,int healthScore) {}
    public record DeviceCompact(String id,String name,String type,String location,String status) {}
    public record AlertCompact(String id,String type,String message,Instant timestamp,String severity) {}
    public record FamilyDetail(String id,String name,String address,String phone,String email,String avatar,int members,Instant createdAt,List<ElderCompact> elders,List<Relative> relatives,List<DeviceCompact> devices,List<AlertCompact> alerts) {}
    public record DeviceDto(String id,String name,String type,String location,String status,Integer battery,Integer signal,String lastActivity,String elderId,String elderName,Instant lastFrame,String currentActivity) {}
    public record EmergencyContact(String name,String phone,String relation) {}
    public record FallEvent(String id,String date,String time,String location,String severity,String response) {}
    public record ElderAiEvent(String id,String date,String time,String type,double confidence,String description) {}
    public record TemperatureRecord(String id,String date,String time,double temperature,String status) {}
    public record ElderDetail(String id,String name,int age,String gender,String room,String avatar,String status,String riskLevel,List<String> medicalHistory,List<DeviceCompact> devices,List<FallEvent> fallEvents,List<ElderAiEvent> aiEvents,List<TemperatureRecord> temperatureRecords,String phone,String address,String birthDate,String admissionDate,EmergencyContact emergencyContact,int healthScore,Health healthMetrics) {}
    public record AiSignal(String label,String value,String tone) {}
    public record AiEventDto(String id,String type,String severity,String title,String description,String details,String elderId,String elderName,String elderAvatar,String room,Integer age,double confidence,Instant timestamp,String status,String deviceId,String deviceName,String snapshot,String snapshotCaption,List<AiSignal> signals,String model,String modelVersion,String acknowledgedBy) {}
    public record AlertActionDto(String id,String label,Instant timestamp,String actor) {}
    public record AlertDto(String id,String type,String severity,String riskLevel,String status,String title,String message,String description,String elderId,String elderName,String elderAvatar,Integer elderAge,String elderRoom,String familyId,String familyName,String familyContact,String deviceId,String deviceName,String deviceType,String deviceLocation,Double confidence,Instant createdAt,Instant acknowledgedAt,Instant resolvedAt,String acknowledgedBy,String resolvedBy,List<AlertActionDto> actions,String snapshot,String snapshotCaption) {}
    public record AlertStats(long total,long critical,long warning,long info,long high,long medium,long low,@JsonProperty("new") long newCount,long acknowledged,long resolved) {}
    public record ReportDto(String id,String name,String type,Instant createdAt,long sizeBytes,String status,int elderCount,int alertCount,String downloadUrl) {}
    public record NotificationDto(String id,String type,String title,String message,Instant createdAt,boolean read) {}
    public record FamilyUpsertRequest(@NotBlank @Size(max=150) String name,@Size(max=500) String address,@NotBlank String phone,@NotBlank @Email String email,String avatar,Integer members) {}
    public record ElderUpsertRequest(@NotBlank @Size(max=150) String name,@NotNull @Min(0) Integer age,String gender,@NotBlank String room,String avatar,String status,String riskLevel,String phone,String address,String birthDate,String admissionDate,List<String> medicalHistory,EmergencyContact emergencyContact,String familyId) {}
    public record DeviceUpsertRequest(@NotBlank @Size(max=150) String name,@NotBlank String type,@NotBlank String location,String elderId) {}
    public record ReportCreateRequest(@NotBlank String type,String elderId,String from,String to) {}
    public record ProfileUpdateRequest(@NotBlank @Size(max=150) String name,@NotBlank @Email String email,String phone) {}
    public record PasswordChangeRequest(@NotBlank String currentPassword,@NotBlank @Size(min=12,max=72) String newPassword,@NotBlank String confirmPassword) {}
    public record PreferencesDto(boolean fallAlerts,boolean vitalAlerts,boolean sosAlerts,boolean systemAlerts,boolean newDeviceLogin,boolean twoFactor) {}
    public record DetectionSettingsDto(boolean maintenance,boolean autoBackup,boolean energySaving,int fallSensitivity,int heartRateThreshold,int inactivityHours,String videoQuality) {}
    public record ErrorResponse(Instant timestamp,int status,String code,String message,Object fieldErrors,String traceId) {}
}
