package com.soin.sgrm.service.pos;

import com.soin.sgrm.model.pos.PTrafficSession;

public interface PTrafficSessionService extends BaseService<Long, PTrafficSession>{

	PTrafficSession findByIdSessionAndUser(Long idSession, Integer idUser);

}
