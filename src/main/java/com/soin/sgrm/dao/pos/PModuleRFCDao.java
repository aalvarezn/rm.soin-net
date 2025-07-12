package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PModuleRFC;

public interface PModuleRFCDao extends BaseDao<Long, PModuleRFC> {

	void deleteAllByRFC(Long id);

	boolean verificationRegisterRFC(Long rfcId, Long moduleId, Long processId);

	List<PModuleRFC> findByIdRFC(Long id);

}
