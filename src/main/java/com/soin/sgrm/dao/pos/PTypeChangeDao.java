package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PTypeChange;

public interface PTypeChangeDao extends BaseDao<Long, PTypeChange>{

	List<PTypeChange> listWithOut();

}
