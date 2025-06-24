package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PBaseSession;

public interface PBaseSessionDao extends BaseDao<Long, PBaseSession> {

	List<PBaseSession> listByUserOrderBySystem(Integer userId);
}
