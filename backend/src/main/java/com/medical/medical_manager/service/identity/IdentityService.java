package com.medical.medical_manager.service.identity;

import com.medical.medical_manager.service.shared.CommonService;
import com.medical.medical_manager.service.portal.PortalMaintenanceService;
import com.medical.medical_manager.dto.user.AuthenticatedUserDto;
import com.medical.medical_manager.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdentityService {
	private final CommonService commonService;
	private final PortalMaintenanceService maintenanceService;

	IdentityService(
		CommonService commonService,
		PortalMaintenanceService maintenanceService
	) {
		this.commonService = commonService;
		this.maintenanceService = maintenanceService;
	}

	@Transactional
	public AuthenticatedUserDto getCurrentUser(String username) {
		maintenanceService.refreshPortalStatus();
		UserAccount user = commonService.findUser(username);
		return new AuthenticatedUserDto(
			user.getUsername(),
			user.getFullName(),
			user.getRole().name()
		);
	}
}
