package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PSystemUser;
import com.soin.sgrm.response.JsonSheet;

public interface PBaseSessionService extends BaseService<Long, PBaseSession>{

	List<PBaseSession> listByUserOrderBySystem(Integer userId);

	JsonSheet<?> findAllButton(Integer sEcho, Integer iDisplayStart, Integer iDisplayLength, String sSearch,
			String dateRange, Integer systemId, List<PSystemUser> systems);

	List<PBaseSession> listBySystems(List<PSystemUser> systems);

}
