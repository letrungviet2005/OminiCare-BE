package com.omnicare.persistence;

import com.omnicare.domain.Domain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public final class Repositories { private Repositories() {} }

interface UserRepository extends JpaRepository<Domain.User,String> { Domain.User findByEmailIgnoreCase(String email); }
interface FamilyRepository extends JpaRepository<Domain.Family,String> {}
interface ElderRepository extends JpaRepository<Domain.Elder,String> {}
interface DeviceRepository extends JpaRepository<Domain.Device,String> {}
interface AiEventRepository extends JpaRepository<Domain.AiEvent,String> { List<Domain.AiEvent> findAllByOrderByTimestampDesc(); }
interface AlertRepository extends JpaRepository<Domain.Alert,String> { List<Domain.Alert> findAllByOrderByCreatedAtDesc(); }
interface AlertActionRepository extends JpaRepository<Domain.AlertAction,Long> { List<Domain.AlertAction> findByAlertIdOrderByTimestampAsc(String alertId); }
interface ReportRepository extends JpaRepository<Domain.Report,String> { List<Domain.Report> findAllByOrderByCreatedAtDesc(); }
interface UserPreferenceRepository extends JpaRepository<Domain.UserPreference,String> {}
interface SystemSettingRepository extends JpaRepository<Domain.SystemSetting,String> {}
interface NotificationRepository extends JpaRepository<Domain.Notification,String> { List<Domain.Notification> findAllByOrderByCreatedAtDesc(); }
