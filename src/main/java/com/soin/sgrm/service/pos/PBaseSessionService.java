package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PBaseSession;

public interface PBaseSessionService extends BaseService<Long, PBaseSession>{

	List<PBaseSession> listByUserOrderBySystem(Integer userId);

}
