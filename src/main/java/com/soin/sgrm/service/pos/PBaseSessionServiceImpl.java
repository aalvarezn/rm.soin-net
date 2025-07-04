package com.soin.sgrm.service.pos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.api.services.sheets.v4.Sheets.Spreadsheets.GetByDataFilter;
import com.soin.sgrm.dao.pos.PBaseSessionDao;
import com.soin.sgrm.dao.pos.PTrafficSessionDao;
import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PSystemUser;
import com.soin.sgrm.model.pos.PTrafficSession;
import com.soin.sgrm.response.JsonSheet;

@Service("PBaseSessionService")
@Transactional("transactionManagerPos")
public class PBaseSessionServiceImpl implements PBaseSessionService{

	@Autowired
	PBaseSessionDao dao;

	@Override
	public PBaseSession findById(Long id) {
	
		return dao.getById(id);
	}

	@Override
	public PBaseSession findByKey(String name, String value) {
		
		return dao.getByKey(name, value);
	}

	@Override
	public List<PBaseSession> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PBaseSession model) {
		dao.save(model);
		
	}

	@Override
	public void delete(Long id) {
		PBaseSession model = findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PBaseSession model) {
		dao.update(model);
	}

	@Override
	public List<PBaseSession> listByUserOrderBySystem(Integer userId) {
		
		return dao.listByUserOrderBySystem(userId);
	}

	@Override
	public JsonSheet<?> findAllButton(Integer sEcho, Integer iDisplayStart, Integer iDisplayLength, String sSearch,
			String dateRange, Integer systemId, List<PSystemUser> systems) {
		Map<String, Object> columns = new HashMap<String, Object>();

		Map<String, String> alias = new HashMap<String, String>();

		alias.put("system", "system");

		Criterion qSrch = null;
		if (sSearch != null && sSearch.length() > 0) {
			qSrch = Restrictions.or(

					Restrictions.like("name", sSearch, MatchMode.ANYWHERE).ignoreCase(),
					Restrictions.like("description", sSearch, MatchMode.ANYWHERE).ignoreCase()

			);
		}
		if (systemId != 0) {
			
			columns.put("system", Restrictions.or(Restrictions.eq("system.id", systemId)));

		} else {
			List<Integer> listaId = new ArrayList<Integer>();
			for (PSystemUser system : systems) {
				listaId.add(system.getId());
			}
			
			columns.put("system", (Restrictions.in("system.id", listaId)));
		}

		List<String> fetchs = new ArrayList<String>();
		/*fetchs.add("releases");
		fetchs.add("files");
		fetchs.add("tracking");
		*/
		fetchs.add("user");
		return dao.findAll(sEcho, iDisplayStart, iDisplayLength, columns, qSrch, fetchs, alias,4);
	}

	@Override
	public List<PBaseSession> listBySystems(List<PSystemUser> systems) {
		
		return dao.listBySystem(systems);
	}
	
}
