package com.medical.medical_manager.dto.admin;

import java.util.List;

public record AdminMetricsDto(
	long totalUsers,
	long activeUsers,
	long inactiveUsers,
	long totalAppointments,
	long scheduledAppointments,
	long totalMessages,
	long unreadMessages,
	long totalClinicalRecords,
	List<MetricValueDto> usersByRole,
	List<MetricValueDto> appointmentsByStatus,
	List<MetricValueDto> clinicalActivity,
	List<MetricValueDto> recentActivity
) {
}
