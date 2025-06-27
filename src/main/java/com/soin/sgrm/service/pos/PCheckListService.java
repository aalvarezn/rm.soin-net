package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PCheckList;

public interface PCheckListService extends BaseService<Long, PCheckList>{

	List<PCheckList> findAllByType(String type);

}
