package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PCheckList;

public interface PCheckListDao extends BaseDao<Long, PCheckList> {

	List<PCheckList> findAllByType(String type);

}
