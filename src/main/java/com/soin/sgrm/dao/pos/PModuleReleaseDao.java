package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PModuleRelease;

public interface PModuleReleaseDao extends BaseDao<Long, PModuleRelease> {

	List<PModuleRelease> findByIdRelease(Integer idRelease);

	void deleteAllByRelease(Integer id);

	boolean verificationRegister(Integer releaseId, Long moduleId, Long processId);

}
