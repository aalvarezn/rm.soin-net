package com.soin.sgrm.dao.pos;

import com.soin.sgrm.model.pos.PTrafficSession;

public interface PTrafficSessionDao extends BaseDao<Long, PTrafficSession> {

	PTrafficSession findByIdSessionAndUser(Long idSession, Integer idUser);
}
