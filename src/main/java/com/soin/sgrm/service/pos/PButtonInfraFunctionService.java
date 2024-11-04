package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PButtonInfraFunction;

public interface PButtonInfraFunctionService extends BaseService<Long, PButtonInfraFunction>{
	public List<PButtonInfraFunction> listButtons(Long id);
}
