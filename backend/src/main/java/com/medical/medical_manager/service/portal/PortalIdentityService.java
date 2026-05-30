package com.medical.medical_manager.service.portal;

import com.medical.medical_manager.service.shared.PortalCommonService;
import com.medical.medical_manager.dto.AuthenticatedUserDto;
import com.medical.medical_manager.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PortalIdentityService {
	private final PortalCommonService commonService;
	private final PortalMaintenanceService maintenanceService;

	PortalIdentityService(
			PortalCommonService commonService,
			PortalMaintenanceService maintenanceService
	) {
		this.commonService = commonService;
		this.maintenanceService = maintenanceService;
	}

	@Transactional
	AuthenticatedUserDto getCurrentUser(String username) {
		maintenanceService.refreshPortalState();
		UserAccount user = commonService.findUser(username);
		return new AuthenticatedUserDto(
				user.getUsername(),
				user.getFullName(),
				user.getRole().name()
		);
	}
}
