package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PModuleRFC;

public interface PModuleRFCService extends BaseService<Long, PModuleRFC>{

	boolean verificationRegisterRFC(Long rfcId, Long moduleId, Long processId);

	void deleteAllByRFC(Long id);

	List<PModuleRFC> findByIdRFC(Long id);

}
