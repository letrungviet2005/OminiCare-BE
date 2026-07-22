package com.omnicare.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** Persistence model. Public fields keep the demo API implementation compact; DTOs remain the external contract. */
public final class Domain {
    private Domain() {}

    @Entity @Table(name="users")
    public static class User {
        @Id public String id; @Column(unique=true, nullable=false) public String email;
        public String passwordHash, name, phone, role, avatar; public boolean enabled = true;
        public User() {} public User(String id,String email,String passwordHash,String name,String role){this.id=id;this.email=email;this.passwordHash=passwordHash;this.name=name;this.role=role;}
    }

    @Entity @Table(name="families")
    public static class Family {
        @Id public String id; public String name,address,phone,email,avatar; public int members; public Instant createdAt;
        public Family() {} public Family(String id,String name,String address,String phone,String email,int members){this.id=id;this.name=name;this.address=address;this.phone=phone;this.email=email;this.members=members;this.createdAt=Instant.now();}
    }

    @Entity @Table(name="elders")
    public static class Elder {
        @Id public String id; public String familyId,name,gender,room,avatar,status,riskLevel,phone,address,birthDate,admissionDate;
        @Column(length=2000) public String medicalHistory; public int age,healthScore; public String emergencyName,emergencyPhone,emergencyRelation;
        public int heartRate,systolic,diastolic,activity,sleep; public Instant lastActivity;
        public Elder() {}
    }

    @Entity @Table(name="devices")
    public static class Device {
        @Id public String id; public String elderId,name,type,location,status,elderName,currentActivity; public Integer battery,signal; public Instant lastActivity,lastFrame;
        public Device() {}
    }

    @Entity @Table(name="ai_events")
    public static class AiEvent {
        @Id public String id; public String type,severity,title,description,details,elderId,elderName,elderAvatar,room,deviceId,deviceName,status,model,modelVersion,snapshot,snapshotCaption,acknowledgedBy;
        public Double confidence; public Integer age; public Instant timestamp; @Column(length=4000) public String signals;
        public AiEvent() {}
    }

    @Entity @Table(name="alerts")
    public static class Alert {
        @Id public String id; public String type,severity,riskLevel,status,title,message,description,elderId,elderName,elderAvatar,elderRoom,familyId,familyName,familyContact,deviceId,deviceName,deviceType,deviceLocation,snapshot,snapshotCaption,acknowledgedBy,resolvedBy;
        public Double confidence; public Integer elderAge; public Instant createdAt,acknowledgedAt,resolvedAt;
        public Alert() {}
    }

    @Entity @Table(name="alert_actions")
    public static class AlertAction {
        @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String alertId,label,actor; public Instant timestamp;
        public AlertAction() {} public AlertAction(String alertId,String label,String actor){this.alertId=alertId;this.label=label;this.actor=actor;this.timestamp=Instant.now();}
    }

    @Entity @Table(name="reports")
    public static class Report {
        @Id public String id; public String name,type,status,downloadUrl; public long sizeBytes; public int elderCount,alertCount; public Instant createdAt;
        public Report() {}
    }

    @Entity @Table(name="user_preferences")
    public static class UserPreference {
        @Id public String userId; public boolean fallAlerts=true, vitalAlerts=true, sosAlerts=true, systemAlerts=true, newDeviceLogin=true, twoFactor;
        public UserPreference() {} public UserPreference(String userId){this.userId=userId;}
    }

    @Entity @Table(name="system_settings")
    public static class SystemSetting {
        @Id public String id = "default"; public boolean maintenance,autoBackup,energySaving; public int fallSensitivity=80,heartRateThreshold=100,inactivityHours=4; public String videoQuality="1080p";
        public SystemSetting() {}
    }

    @Entity @Table(name="notifications")
    public static class Notification {
        @Id public String id; public String type,title,message; public boolean read; public Instant createdAt;
        public Notification() {}
    }
}
