package com.omnicare.persistence;

import com.omnicare.api.ApiModels.*;
import com.omnicare.domain.Domain;
import com.omnicare.security.JwtService;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class OmniCareService {
    private final UserRepository users;
    private final FamilyRepository families;
    private final ElderRepository elders;
    private final DeviceRepository devices;
    private final AiEventRepository events;
    private final AlertRepository alerts;
    private final AlertActionRepository actions;
    private final ReportRepository reports;
    private final UserPreferenceRepository preferences;
    private final SystemSettingRepository settings;
    private final NotificationRepository notifications;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public OmniCareService(UserRepository users, FamilyRepository families, ElderRepository elders,
            DeviceRepository devices, AiEventRepository events, AlertRepository alerts, AlertActionRepository actions,
            ReportRepository reports, UserPreferenceRepository preferences, SystemSettingRepository settings,
            NotificationRepository notifications, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.families = families;
        this.elders = elders;
        this.devices = devices;
        this.events = events;
        this.alerts = alerts;
        this.actions = actions;
        this.reports = reports;
        this.preferences = preferences;
        this.settings = settings;
        this.notifications = notifications;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostConstruct
    public void seed() {
        if (users.count() > 0)
            return;
        users.save(new Domain.User("USR-001", "admin@omnicare.ai", encoder.encode("Admin123!"), "Admin User", "ADMIN"));
        String[] names = { "Nguyễn Thị Lan", "Trần Văn Minh", "Phạm Thị Hương", "Lê Văn Tuấn", "Hoàng Thị Mai",
                "Đặng Văn Hùng" };
        String[] rooms = { "201", "105", "302", "108", "205", "310" };
        String[] familyIds = { "F-002", "F-006", "F-003", "F-004", "F-005", "F-001" };
        String[] familyNames = { "Gia đình bà Lan", "Gia đình ông Minh", "Gia đình bà Hương", "Gia đình ông Tuấn",
                "Gia đình bà Mai", "Gia đình ông Hùng" };
        String[] phones = { "0912 345 678", "0944 555 666", "0938 111 222", "0977 888 555", "0966 222 333",
                "0901 234 567" };
        for (int i = 0; i < 6; i++) {
            families.save(new Domain.Family(familyIds[i], familyNames[i], "Cơ sở OmniCare, TP.HCM", phones[i],
                    "family" + (i + 1) + "@example.com", 2));
        }
        for (int i = 0; i < 6; i++) {
            Domain.Elder e = new Domain.Elder();
            e.id = String.valueOf(i + 1);
            e.familyId = familyIds[i];
            e.name = names[i];
            e.age = 75 + i;
            e.gender = i % 2 == 0 ? "Nữ" : "Nam";
            e.room = rooms[i];
            e.avatar = "";
            e.status = i == 2 ? "critical" : (i == 0 || i == 5 ? "attention" : "stable");
            e.riskLevel = i == 2 ? "high" : (i == 0 || i == 5 ? "medium" : "low");
            e.phone = "+84 123 456 789";
            e.address = "Cơ sở OmniCare, TP.HCM";
            e.birthDate = "1945-01-01";
            e.admissionDate = "2026-01-10";
            e.medicalHistory = i == 2 ? "Tiểu đường type 2|Tăng huyết áp|Viêm khớp" : "Tăng huyết áp";
            e.emergencyName = "Người thân";
            e.emergencyPhone = phones[i];
            e.emergencyRelation = "Con";
            e.healthScore = i == 2 ? 62 : 94 - i;
            e.heartRate = i == 2 ? 105 : 72 + i * 3;
            e.systolic = 120 + i * 5;
            e.diastolic = 80 + i;
            e.activity = 65 + i * 3;
            e.sleep = 72 + i * 2;
            e.lastActivity = Instant.now().minus(i * 10L, ChronoUnit.MINUTES);
            elders.save(e);
            Domain.Device d = new Domain.Device();
            d.id = "CAM-00" + (i + 1);
            d.elderId = e.id;
            d.elderName = e.name;
            d.name = "Camera Phòng " + e.room;
            d.type = "camera";
            d.location = "Phòng " + e.room;
            d.status = i == 5 ? "offline" : "online";
            d.battery = i == 5 ? null : 90 - i * 5;
            d.signal = i == 5 ? 0 : 95 - i * 3;
            d.lastActivity = Instant.now().minus(i * 5L, ChronoUnit.MINUTES);
            d.lastFrame = d.lastActivity;
            d.currentActivity = i == 1 ? "Đang ngủ" : "Đang theo dõi";
            devices.save(d);
        }
        for (int i = 0; i < 8; i++) {
            Domain.Alert a = new Domain.Alert();
            a.id = "AL-24" + (1 + i);
            a.type = i == 0 ? "fall" : i == 1 ? "vital" : i == 2 ? "sos" : i == 3 ? "medication" : "system";
            a.severity = i < 3 ? "critical" : "info";
            a.riskLevel = i < 3 ? "HIGH" : "LOW";
            a.status = i < 2 ? "new" : "resolved";
            a.title = i == 0 ? "Phát hiện té ngã"
                    : i == 1 ? "Dấu hiệu sinh tồn bất thường" : i == 2 ? "Tín hiệu SOS khẩn cấp" : "Sự kiện hệ thống";
            a.message = "Cảnh báo từ hệ thống AI OmniCare";
            a.description = "Cần nhân viên kiểm tra và xử lý";
            int elder = i % 6;
            a.elderId = String.valueOf(elder + 1);
            a.elderName = names[elder];
            a.elderAge = elders.findById(a.elderId).map(x -> x.age).orElse(0);
            a.elderRoom = rooms[elder];
            a.familyId = familyIds[elder];
            a.familyName = familyNames[elder];
            a.familyContact = phones[elder];
            a.deviceId = "CAM-00" + (elder + 1);
            a.deviceName = "Camera Phòng " + rooms[elder];
            a.deviceType = "Camera AI";
            a.deviceLocation = "Phòng " + rooms[elder];
            a.confidence = 90.0 + i;
            a.createdAt = Instant.now().minus(i * 30L, ChronoUnit.MINUTES);
            if (a.status.equals("resolved")) {
                a.acknowledgedAt = a.createdAt.plusSeconds(60);
                a.resolvedAt = a.createdAt.plusSeconds(180);
                a.acknowledgedBy = "Admin User";
                a.resolvedBy = "Admin User";
            }
            alerts.save(a);
        }
        for (int i = 0; i < 3; i++) {
            Domain.AiEvent e = new Domain.AiEvent();
            e.id = "EV-240" + (i + 1);
            e.type = i == 0 ? "fall" : i == 1 ? "abnormal_heart" : "activity";
            e.severity = i == 0 ? "critical" : "warning";
            e.title = i == 0 ? "Phát hiện té ngã" : "Phát hiện bất thường AI";
            e.description = "Camera AI phát hiện sự kiện với độ tin cậy cao";
            e.details = "Phân tích từ OmniCare AI Engine";
            e.elderId = String.valueOf(i + 1);
            e.elderName = names[i];
            e.room = rooms[i];
            e.age = elders.findById(e.elderId).map(x -> x.age).orElse(0);
            e.confidence = 96.0 - i * 4;
            e.timestamp = Instant.now().minus(i * 15L, ChronoUnit.MINUTES);
            e.status = i == 0 ? "pending" : "reviewed";
            e.deviceId = "CAM-00" + (i + 1);
            e.deviceName = "Camera Phòng " + rooms[i];
            e.model = "OmniCare-Vision";
            e.modelVersion = "v1.0";
            events.save(e);
        }
        String[] reportTypes = { "monthly", "weekly", "health", "incident", "ai" };
        for (int i = 0; i < reportTypes.length; i++) {
            Domain.Report r = new Domain.Report();
            r.id = "R-00" + (i + 1);
            r.name = "OmniCare " + reportTypes[i] + " report";
            r.type = reportTypes[i];
            r.status = "completed";
            r.createdAt = Instant.now().minus(i * 3L, ChronoUnit.DAYS);
            r.sizeBytes = 850_000L + i * 420_000L;
            r.elderCount = "health".equals(r.type) ? 1 : (int) elders.count();
            r.alertCount = Math.max(1, 12 - i);
            r.downloadUrl = "/api/reports/" + r.id + "/download";
            reports.save(r);
        }
        preferences.save(new Domain.UserPreference("USR-001"));
        settings.save(new Domain.SystemSetting());
        for (int i = 1; i <= 4; i++) {
            Domain.Notification n = new Domain.Notification();
            n.id = "NT-00" + i;
            n.type = i == 1 ? "critical" : "info";
            n.title = i == 1 ? "Fall Detected" : "Camera Connected";
            n.message = "Nguyễn Thị Lan - Phòng 201";
            n.createdAt = Instant.now().minus(i * 15L, ChronoUnit.MINUTES);
            n.read = i > 2;
            notifications.save(n);
        }
    }

    public AuthResponse login(LoginRequest req) {
        Domain.User u = users.findByEmailIgnoreCase(req.email());
        if (u == null || !encoder.matches(req.password(), u.passwordHash))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        Instant exp = Instant.now().plusSeconds(jwt.expirationSeconds());
        return new AuthResponse(jwt.issue(u.id, u.email, u.role), "Bearer", exp, user(u));
    }

    public UserDto me(String id) {
        return user(users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
    }

    private UserDto user(Domain.User u) {
        return new UserDto(u.id, u.name, u.email, u.phone, u.role, u.avatar);
    }

    public DashboardStats dashboard() {
        long total = elders.count(),
                active = alerts.findAll().stream().filter(a -> !"resolved".equals(a.status)).count(),
                online = devices.findAll().stream().filter(d -> "online".equals(d.status)).count();
        return new DashboardStats((int) total, (int) active, (int) online, 2.5, 94,
                List.of(new Trend("Tổng cư dân", total, 8.2), new Trend("Cảnh báo hôm nay", active, -15.3),
                        new Trend("Thời gian phản hồi TB", 2.5, -22.1), new Trend("Điểm sức khỏe", 94, 3.4)));
    }

    public List<ActivityData> activity() {
        return java.util.stream.IntStream.range(0, 24)
                .mapToObj(i -> new ActivityData(String.format("%02d:00", i), 5 + (i * 7 % 10), i % 5)).toList();
    }

    public List<HealthMetric> health() {
        return java.util.stream.IntStream.range(0, 7)
                .mapToObj(i -> new HealthMetric("Ngày " + (i + 1), 70 + i, 60 + i * 3, 75 + i * 2)).toList();
    }

    public List<ResidentDto> residents(String q, String status) {
        return elders.findAll().stream().filter(e -> match(q, e.name, e.room) && matchStatus(status, e.status))
                .map(this::resident).toList();
    }

    public ResidentDto resident(String id) {
        return resident(elders.findById(id).orElseThrow(() -> notFound("Resident")));
    }

    private ResidentDto resident(Domain.Elder e) {
        return new ResidentDto(e.id, e.name, e.age, e.room, e.avatar, e.status, e.lastActivity,
                new Health(e.heartRate, e.systolic + "/" + e.diastolic, e.activity, e.sleep));
    }

    public PageResponse<FamilySummary> familyPage(String q, int page, int size) {
        List<FamilySummary> all = families.findAll().stream().filter(f -> match(q, f.name, f.address, f.email))
                .map(this::familySummary).toList();
        return page(all, page, size);
    }

    public FamilyDetail family(String id) {
        Domain.Family f = families.findById(id).orElseThrow(() -> notFound("Family"));
        return familyDetail(f);
    }

    private FamilySummary familySummary(Domain.Family f) {
        int ec = (int) elders.findAll().stream().filter(e -> f.id.equals(e.familyId)).count();
        int ac = (int) alerts.findAll().stream().filter(a -> f.id.equals(a.familyId) && !"resolved".equals(a.status))
                .count();
        return new FamilySummary(f.id, f.name, f.address, f.phone, f.email, f.avatar, f.members, ec, ac, f.createdAt);
    }

    private FamilyDetail familyDetail(Domain.Family f) {
        List<ElderCompact> es = elders.findAll().stream().filter(e -> f.id.equals(e.familyId))
                .map(e -> new ElderCompact(e.id, e.name, e.age, e.room, e.avatar, e.status, e.healthScore)).toList();
        List<DeviceCompact> ds = devices.findAll().stream()
                .filter(d -> es.stream().anyMatch(e -> e.id().equals(d.elderId)))
                .map(d -> new DeviceCompact(d.id, d.name, d.type, d.location, d.status)).toList();
        List<AlertCompact> as = alerts.findAll().stream().filter(a -> f.id.equals(a.familyId))
                .map(a -> new AlertCompact(a.id, a.type, a.message, a.createdAt, a.severity)).toList();
        return new FamilyDetail(f.id, f.name, f.address, f.phone, f.email, f.avatar, f.members, f.createdAt, es,
                List.of(new Relative("R-" + f.id, "Người thân", "Con trai", "", f.phone, f.email)), ds, as);
    }

    public FamilyDetail saveFamily(String id, FamilyUpsertRequest r) {
        Domain.Family f = id == null ? new Domain.Family()
                : families.findById(id).orElseThrow(() -> notFound("Family"));
        if (id == null)
            f.id = "F-" + UUID.randomUUID();
        f.name = r.name();
        f.address = r.address();
        f.phone = r.phone();
        f.email = r.email();
        f.avatar = r.avatar();
        f.members = r.members() == null ? 1 : r.members();
        if (f.createdAt == null)
            f.createdAt = Instant.now();
        return familyDetail(families.save(f));
    }

    public void deleteFamily(String id) {
        families.deleteById(id);
    }

    public PageResponse<ElderDetail> elderPage(String q, String status, String risk, int page, int size) {
        List<ElderDetail> all = elders.findAll().stream().filter(
                e -> match(q, e.name, e.room) && matchStatus(status, e.status) && matchStatus(risk, e.riskLevel))
                .map(this::elderDetail).toList();
        return page(all, page, size);
    }

    public ElderDetail elder(String id) {
        return elderDetail(elders.findById(id).orElseThrow(() -> notFound("Elder")));
    }

    private ElderDetail elderDetail(Domain.Elder e) {
        List<DeviceCompact> ds = devices.findAll().stream().filter(d -> e.id.equals(d.elderId))
                .map(d -> new DeviceCompact(d.id, d.name, d.type, d.location, d.status)).toList();
        return new ElderDetail(e.id, e.name, e.age, e.gender, e.room, e.avatar, e.status, e.riskLevel,
                split(e.medicalHistory), ds,
                List.of(new FallEvent("F-" + e.id, "2026-06-28", "14:32", "Phòng " + e.room, "critical", "Đã xử lý")),
                List.of(new ElderAiEvent("EV-" + e.id, "2026-06-28", "14:32", "activity", 92,
                        "Hoạt động được phân tích")),
                List.of(new TemperatureRecord("T-" + e.id, "2026-06-28", "10:00", 36.7, "normal")), e.phone, e.address,
                e.birthDate, e.admissionDate,
                new EmergencyContact(e.emergencyName, e.emergencyPhone, e.emergencyRelation), e.healthScore,
                new Health(e.heartRate, e.systolic + "/" + e.diastolic, e.activity, e.sleep));
    }

    public ElderDetail saveElder(String id, ElderUpsertRequest r) {
        Domain.Elder e = id == null ? new Domain.Elder() : elders.findById(id).orElseThrow(() -> notFound("Elder"));
        if (id == null)
            e.id = UUID.randomUUID().toString();
        e.name = r.name();
        e.age = r.age();
        e.gender = r.gender();
        e.room = r.room();
        e.avatar = r.avatar();
        e.status = r.status() == null ? "stable" : r.status();
        e.riskLevel = r.riskLevel() == null ? "low" : r.riskLevel();
        e.phone = r.phone();
        e.address = r.address();
        e.birthDate = r.birthDate();
        e.admissionDate = r.admissionDate();
        e.medicalHistory = r.medicalHistory() == null ? "" : String.join("|", r.medicalHistory());
        e.familyId = r.familyId();
        if (r.emergencyContact() != null) {
            e.emergencyName = r.emergencyContact().name();
            e.emergencyPhone = r.emergencyContact().phone();
            e.emergencyRelation = r.emergencyContact().relation();
        }
        if (e.lastActivity == null)
            e.lastActivity = Instant.now();
        return elderDetail(elders.save(e));
    }

    public void deleteElder(String id) {
        elders.deleteById(id);
    }

    public PageResponse<DeviceDto> devicePage(String q, String status, int page, int size) {
        List<DeviceDto> all = devices.findAll().stream()
                .filter(d -> match(q, d.name, d.location, d.elderName) && matchStatus(status, d.status))
                .map(this::device).toList();
        return page(all, page, size);
    }

    private DeviceDto device(Domain.Device d) {
        return new DeviceDto(d.id, d.name, d.type, d.location, d.status, d.battery, d.signal,
                d.lastActivity == null ? null : d.lastActivity.toString(), d.elderId, d.elderName, d.lastFrame,
                d.currentActivity);
    }

    public DeviceDto device(String id) {
        return device(devices.findById(id).orElseThrow(() -> notFound("Device")));
    }

    public DeviceDto saveDevice(String id, DeviceUpsertRequest r) {
        Domain.Device d = id == null ? new Domain.Device() : devices.findById(id).orElseThrow(() -> notFound("Device"));
        if (id == null)
            d.id = "DEV-" + UUID.randomUUID();
        d.name = r.name();
        d.type = r.type();
        d.location = r.location();
        d.elderId = r.elderId();
        d.elderName = r.elderId() == null ? null : elders.findById(r.elderId()).map(e -> e.name).orElse(null);
        if (d.status == null)
            d.status = "offline";
        if (d.lastActivity == null)
            d.lastActivity = Instant.now();
        return device(devices.save(d));
    }

    public void deleteDevice(String id) {
        devices.deleteById(id);
    }

    public List<MonitoringFeed> feed() {
        return devices.findAll().stream()
                .map(d -> new MonitoringFeed(d.id, d.id, d.location, d.status, d.lastFrame, d.currentActivity,
                        (int) alerts.findAll().stream()
                                .filter(a -> d.id.equals(a.deviceId) && !"resolved".equals(a.status)).count()))
                .toList();
    }

    public PageResponse<AiEventDto> eventPage(String q, String type, String severity, String status, int page,
            int size) {
        List<AiEventDto> all = events.findAllByOrderByTimestampDesc().stream()
                .filter(e -> match(q, e.id, e.title, e.description, e.elderName) && matchStatus(type, e.type)
                        && matchStatus(severity, e.severity) && matchStatus(status, e.status))
                .map(this::event).toList();
        return page(all, page, size);
    }

    public AiEventDto event(String id) {
        return event(events.findById(id).orElseThrow(() -> notFound("AI event")));
    }

    private AiEventDto event(Domain.AiEvent e) {
        return new AiEventDto(e.id, e.type, e.severity, e.title, e.description, e.details, e.elderId, e.elderName,
                e.elderAvatar, e.room, e.age, e.confidence, e.timestamp, e.status, e.deviceId, e.deviceName, e.snapshot,
                e.snapshotCaption, List.of(), e.model, e.modelVersion, e.acknowledgedBy);
    }

    public AiEventDto review(String id, String actor) {
        Domain.AiEvent e = events.findById(id).orElseThrow(() -> notFound("AI event"));
        e.status = "reviewed";
        e.acknowledgedBy = actor;
        return event(events.save(e));
    }

    public Map<String, Object> eventStats() {
        List<Domain.AiEvent> x = events.findAll();
        return Map.of("total", x.size(), "critical", x.stream().filter(e -> "critical".equals(e.severity)).count(),
                "warning", x.stream().filter(e -> "warning".equals(e.severity)).count(), "pending",
                x.stream().filter(e -> "pending".equals(e.status)).count(), "avgConfidence",
                x.stream().mapToDouble(e -> e.confidence == null ? 0 : e.confidence).average().orElse(0));
    }

    public PageResponse<AlertDto> alertPage(String q, String type, String risk, String severity, String status,
            String sortBy, String sortDir, int page, int size) {
        List<Domain.Alert> raw = alerts.findAllByOrderByCreatedAtDesc().stream()
                .filter(a -> match(q, a.id, a.title, a.message, a.elderName, a.familyName, a.deviceName)
                        && matchStatus(type, a.type) && matchStatus(risk, a.riskLevel)
                        && matchStatus(normalizeStatus(status), a.status))
                .toList();
        Comparator<Domain.Alert> c = Comparator.comparing(a -> a.createdAt);
        if ("riskLevel".equals(sortBy))
            c = Comparator.comparing(a -> a.riskLevel);
        if ("status".equals(sortBy))
            c = Comparator.comparing(a -> a.status);
        if ("type".equals(sortBy))
            c = Comparator.comparing(a -> a.type);
        if (!"asc".equalsIgnoreCase(sortDir))
            c = c.reversed();
        List<AlertDto> all = raw.stream().sorted(c).map(this::alert).toList();
        return page(all, page, size);
    }

    private String normalizeStatus(String requested) {
        return "acknowledged".equalsIgnoreCase(requested) ? "in_progress" : requested;
    }

    public AlertDto alert(String id) {
        return alert(alerts.findById(id).orElseThrow(() -> notFound("Alert")));
    }

    private AlertDto alert(Domain.Alert a) {
        List<AlertActionDto> as = actions.findByAlertIdOrderByTimestampAsc(a.id).stream()
                .map(x -> new AlertActionDto(String.valueOf(x.id), x.label, x.timestamp, x.actor)).toList();
        return new AlertDto(a.id, a.type, a.severity, a.riskLevel, a.status, a.title, a.message, a.description,
                a.elderId, a.elderName, a.elderAvatar, a.elderAge, a.elderRoom, a.familyId, a.familyName,
                a.familyContact, a.deviceId, a.deviceName, a.deviceType, a.deviceLocation, a.confidence, a.createdAt,
                a.acknowledgedAt, a.resolvedAt, a.acknowledgedBy, a.resolvedBy, as, a.snapshot, a.snapshotCaption);
    }

    public AlertStats alertStats() {
        List<Domain.Alert> x = alerts.findAll();
        return new AlertStats(x.size(), count(x, "critical"), count(x, "warning"), count(x, "info"), count(x, "HIGH"),
                count(x, "MEDIUM"), count(x, "LOW"), x.stream().filter(a -> "new".equals(a.status)).count(),
                x.stream().filter(a -> "in_progress".equals(a.status)).count(),
                x.stream().filter(a -> "resolved".equals(a.status)).count());
    }

    private long count(List<Domain.Alert> x, String value) {
        return x.stream().filter(a -> value.equals(a.severity) || value.equals(a.riskLevel)).count();
    }

    public AlertDto acknowledge(String id, String actor) {
        Domain.Alert a = alerts.findById(id).orElseThrow(() -> notFound("Alert"));
        if (!"resolved".equals(a.status)) {
            a.status = "in_progress";
            if (a.acknowledgedAt == null) {
                a.acknowledgedAt = Instant.now();
                a.acknowledgedBy = actor;
                actions.save(new Domain.AlertAction(a.id, "Xác nhận tiếp nhận", actor));
            }
        }
        return alert(alerts.save(a));
    }

    public AlertDto resolve(String id, String actor) {
        Domain.Alert a = alerts.findById(id).orElseThrow(() -> notFound("Alert"));
        if (!"resolved".equals(a.status)) {
            a.status = "resolved";
            a.resolvedAt = Instant.now();
            a.resolvedBy = actor;
            actions.save(new Domain.AlertAction(a.id, "Đóng cảnh báo", actor));
        }
        return alert(alerts.save(a));
    }

    public PageResponse<ReportDto> reportPage(String q, String type, int page, int size) {
        List<ReportDto> x = reports.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> match(q, r.name) && matchStatus(type, r.type)).map(this::report).toList();
        return page(x, page, size);
    }

    public ReportDto report(String id) {
        return report(reports.findById(id).orElseThrow(() -> notFound("Report")));
    }

    private ReportDto report(Domain.Report r) {
        return new ReportDto(r.id, r.name, r.type, r.createdAt, r.sizeBytes, r.status, r.elderCount, r.alertCount,
                r.downloadUrl);
    }

    public ReportDto createReport(ReportCreateRequest req) {
        Domain.Report r = new Domain.Report();
        r.id = "R-" + UUID.randomUUID();
        r.name = "OmniCare " + req.type() + " report";
        r.type = req.type();
        r.status = "completed";
        r.createdAt = Instant.now();
        r.sizeBytes = 1024 * 1024;
        r.elderCount = (int) elders.count();
        r.alertCount = (int) alerts.count();
        r.downloadUrl = "/api/reports/" + r.id + "/download";
        return report(reports.save(r));
    }

    public UserDto updateProfile(String id, ProfileUpdateRequest r) {
        Domain.User u = users.findById(id).orElseThrow(() -> notFound("User"));
        u.name = r.name();
        u.email = r.email();
        u.phone = r.phone();
        return user(users.save(u));
    }

    public void changePassword(String id, PasswordChangeRequest r) {
        if (!r.newPassword().equals(r.confirmPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        Domain.User u = users.findById(id).orElseThrow(() -> notFound("User"));
        if (!encoder.matches(r.currentPassword(), u.passwordHash))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is invalid");
        u.passwordHash = encoder.encode(r.newPassword());
        users.save(u);
    }

    public PreferencesDto preferences(String id) {
        Domain.UserPreference p = preferences.findById(id)
                .orElseGet(() -> preferences.save(new Domain.UserPreference(id)));
        return new PreferencesDto(p.fallAlerts, p.vitalAlerts, p.sosAlerts, p.systemAlerts, p.newDeviceLogin,
                p.twoFactor);
    }

    public PreferencesDto updatePreferences(String id, PreferencesDto r) {
        Domain.UserPreference p = preferences.findById(id).orElse(new Domain.UserPreference(id));
        p.fallAlerts = r.fallAlerts();
        p.vitalAlerts = r.vitalAlerts();
        p.sosAlerts = r.sosAlerts();
        p.systemAlerts = r.systemAlerts();
        p.newDeviceLogin = r.newDeviceLogin();
        p.twoFactor = r.twoFactor();
        preferences.save(p);
        return r;
    }

    public DetectionSettingsDto detection() {
        Domain.SystemSetting s = settings.findById("default")
                .orElseGet(() -> settings.save(new Domain.SystemSetting()));
        return new DetectionSettingsDto(s.maintenance, s.autoBackup, s.energySaving, s.fallSensitivity,
                s.heartRateThreshold, s.inactivityHours, s.videoQuality);
    }

    public DetectionSettingsDto updateDetection(DetectionSettingsDto r) {
        if (r.fallSensitivity() < 0 || r.fallSensitivity() > 100 || r.heartRateThreshold() < 30
                || r.heartRateThreshold() > 250 || r.inactivityHours() < 1 || r.inactivityHours() > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid detection settings");
        Domain.SystemSetting s = settings.findById("default").orElse(new Domain.SystemSetting());
        s.maintenance = r.maintenance();
        s.autoBackup = r.autoBackup();
        s.energySaving = r.energySaving();
        s.fallSensitivity = r.fallSensitivity();
        s.heartRateThreshold = r.heartRateThreshold();
        s.inactivityHours = r.inactivityHours();
        s.videoQuality = r.videoQuality();
        settings.save(s);
        return r;
    }

    public PageResponse<NotificationDto> notificationPage(int page, int size) {
        return page(
                notifications.findAllByOrderByCreatedAtDesc().stream()
                        .map(n -> new NotificationDto(n.id, n.type, n.title, n.message, n.createdAt, n.read)).toList(),
                page, size);
    }

    public void readAll() {
        notifications.findAll().forEach(n -> {
            n.read = true;
            notifications.save(n);
        });
    }

    public Map<String, Object> search(String q) {
        String needle = q == null ? "" : q.toLowerCase();
        return Map.of("elders",
                elders.findAll().stream().filter(e -> match(needle, e.name, e.room)).map(this::resident).toList(),
                "families",
                families.findAll().stream().filter(f -> match(needle, f.name, f.email)).map(this::familySummary)
                        .toList(),
                "devices",
                devices.findAll().stream().filter(d -> match(needle, d.name, d.location)).map(this::device).toList(),
                "alerts", alerts.findAll().stream().filter(a -> match(needle, a.id, a.title, a.message))
                        .map(this::alert).toList());
    }

    public Map<String, Object> systemStatus() {
        return Map.of("status", "operational", "camerasOnline",
                devices.findAll().stream().filter(d -> "online".equals(d.status)).count(), "aiEngine", "active",
                "lastSync", Instant.now());
    }

    private static boolean match(String q, String... values) {
        if (q == null || q.isBlank())
            return true;
        String n = q.toLowerCase();
        return Arrays.stream(values).filter(Objects::nonNull).anyMatch(v -> v.toLowerCase().contains(n));
    }

    private static boolean matchStatus(String value, String actual) {
        return value == null || value.isBlank() || "all".equalsIgnoreCase(value) || value.equalsIgnoreCase(actual);
    }

    private static List<String> split(String s) {
        return s == null || s.isBlank() ? List.of() : Arrays.asList(s.split("\\|"));
    }

    private static <T> PageResponse<T> page(List<T> list, int page, int size) {
        int p = Math.max(1, page), s = Math.min(50, Math.max(1, size)), total = list.size(),
                pages = Math.max(1, (int) Math.ceil(total / (double) s));
        p = Math.min(p, pages);
        int from = Math.min((p - 1) * s, total), to = Math.min(from + s, total);
        return new PageResponse<>(list.subList(from, to), total, p, s, pages);
    }

    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }
}
