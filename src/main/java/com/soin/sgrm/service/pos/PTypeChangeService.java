package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PTypeChange;

public interface PTypeChangeService extends BaseService<Long, PTypeChange>{

	List<PTypeChange> listWithOut();

}
