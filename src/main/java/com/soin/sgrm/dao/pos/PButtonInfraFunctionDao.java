package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PButtonInfraFunction;

public interface PButtonInfraFunctionDao extends BaseDao<Long, PButtonInfraFunction> {
	public List<PButtonInfraFunction> listButtons(Long id);

}
